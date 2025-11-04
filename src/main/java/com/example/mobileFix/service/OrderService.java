package com.example.mobileFix.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.mobileFix.dto.OrderDTO;
import com.example.mobileFix.exception.BusinessException;
import com.example.mobileFix.exception.ResourceNotFoundException;
import com.example.mobileFix.model.Device;
import com.example.mobileFix.model.RepairOrder;
import com.example.mobileFix.model.User;
import com.example.mobileFix.model.enums.OrderStatus;
import com.example.mobileFix.model.enums.Role;
import com.example.mobileFix.repository.DeviceRepository;
import com.example.mobileFix.repository.OrderRepository;
import com.example.mobileFix.repository.UserRepository;

/**
 * Service layer for Repair Order management.
 * Contains business logic for order lifecycle, validation, and authorization.
 */
@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    /**
     * Get all orders filtered by role.
     * - USER: sees only their own orders
     * - TECH: sees assigned orders
     * - ADMIN: sees all orders
     */
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        User currentUser = getCurrentUser();

        if (currentUser.getRole() == Role.USER) {
            return orderRepository.findByCustomer(currentUser, pageable)
                    .map(this::convertToDTO);
        } else if (currentUser.getRole() == Role.TECH) {
            return orderRepository.findByAssignedTech(currentUser, pageable)
                    .map(this::convertToDTO);
        } else {
            // ADMIN sees all
            return orderRepository.findAll(pageable)
                    .map(this::convertToDTO);
        }
    }

    /**
     * Get orders filtered by status.
     */
    public Page<OrderDTO> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable)
                .map(this::convertToDTO);
    }

    /**
     * Get order by ID with authorization check.
     */
    public OrderDTO getOrderById(Long id) {
        RepairOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
        
        authorizeOrderAccess(order);
        return convertToDTO(order);
    }

    /**
     * Create a new repair order.
     * Only USER role can create orders for themselves.
     */
    public OrderDTO createOrder(OrderDTO orderDTO) {
        User currentUser = getCurrentUser();
        
        if (currentUser.getRole() != Role.USER) {
            throw new AccessDeniedException("Only users can create repair orders");
        }

        // Validate device exists
        Device device = deviceRepository.findById(orderDTO.getDeviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with ID: " + orderDTO.getDeviceId()));

        RepairOrder order = new RepairOrder();
        order.setCustomer(currentUser);
        order.setDevice(device);
        order.setIssueDescription(orderDTO.getIssueDescription());
        order.setStatus(OrderStatus.PENDING);

        RepairOrder savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    /**
     * Assign a technician to an order.
     * Only ADMIN can assign technicians.
     */
    public OrderDTO assignTechnician(Long orderId, Long technicianId) {
        User currentUser = getCurrentUser();
        
        if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only administrators can assign technicians");
        }

        RepairOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found with ID: " + technicianId));

        if (technician.getRole() != Role.TECH) {
            throw new BusinessException("User must have TECH role to be assigned as technician");
        }

        order.setAssignedTech(technician);
        RepairOrder updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }

    /**
     * Change order status with validation of valid transitions.
     * Valid transitions:
     * - PENDING → IN_PROGRESS → READY → DELIVERED
     * - Any status → CANCELED (if not already delivered)
     */
    public OrderDTO changeStatus(Long orderId, OrderStatus newStatus, String techNotes) {
        User currentUser = getCurrentUser();
        
        RepairOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        authorizeStatusChange(currentUser, order);

        // Validate status transition
        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        if (techNotes != null && !techNotes.isEmpty()) {
            order.setTechNotes(techNotes);
        }

        RepairOrder updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }

    /**
     * Delete an order.
     * - USER can delete only their own orders with PENDING status
     * - ADMIN can delete any order
     */
    public void deleteOrder(Long orderId) {
        User currentUser = getCurrentUser();
        
        RepairOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (currentUser.getRole() == Role.USER) {
            if (!order.getCustomer().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("You can only delete your own orders");
            }
            if (order.getStatus() != OrderStatus.PENDING) {
                throw new BusinessException("Can only delete orders with PENDING status");
            }
        } else if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Unauthorized to delete order");
        }

        orderRepository.delete(order);
    }

    /**
     * Validate status transition.
     * Valid transitions:
     * - PENDING → IN_PROGRESS
     * - IN_PROGRESS → READY
     * - READY → DELIVERED
     * - Any → CANCELED (except DELIVERED)
     */
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == newStatus) {
            throw new BusinessException("Order is already in " + newStatus + " status");
        }

        // CANCELED is terminal
        if (currentStatus == OrderStatus.CANCELED) {
            throw new BusinessException("Cannot change status of a canceled order");
        }

        // Cannot uncanceled a delivered order
        if (currentStatus == OrderStatus.DELIVERED && newStatus != OrderStatus.DELIVERED) {
            throw new BusinessException("Cannot change status of a delivered order");
        }

        // CANCELED can be applied from any status (except terminal ones)
        if (newStatus == OrderStatus.CANCELED) {
            return;
        }

        // Valid forward transitions
        boolean validTransition = false;
        switch (currentStatus) {
            case PENDING:
                validTransition = newStatus == OrderStatus.IN_PROGRESS;
                break;
            case IN_PROGRESS:
                validTransition = newStatus == OrderStatus.READY;
                break;
            case READY:
                validTransition = newStatus == OrderStatus.DELIVERED;
                break;
            case DELIVERED:
            case CANCELED:
                validTransition = false;
                break;
        }

        if (!validTransition) {
            throw new BusinessException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }

    /**
     * Authorize access to order based on role and ownership.
     */
    private void authorizeOrderAccess(RepairOrder order) {
        User currentUser = getCurrentUser();

        if (currentUser.getRole() == Role.USER) {
            if (!order.getCustomer().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("You do not have access to this order");
            }
        } else if (currentUser.getRole() == Role.TECH) {
            if (order.getAssignedTech() == null || !order.getAssignedTech().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("This order is not assigned to you");
            }
        }
        // ADMIN can access any order
    }

    /**
     * Authorize status change based on role.
     */
    private void authorizeStatusChange(User currentUser, RepairOrder order) {
        if (currentUser.getRole() == Role.TECH) {
            if (order.getAssignedTech() == null || !order.getAssignedTech().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("This order is not assigned to you");
            }
        } else if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only technicians and admins can change order status");
        }
    }

    /**
     * Get current authenticated user.
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    /**
     * Convert RepairOrder entity to OrderDTO.
     */
    private OrderDTO convertToDTO(RepairOrder order) {
        return new OrderDTO(
                order.getId(),
                order.getDevice().getId(),
                order.getDevice().getBrand() + " " + order.getDevice().getModel(),
                order.getIssueDescription(),
                order.getStatus(),
                order.getCustomer().getId(),
                order.getCustomer().getFullName(),
                order.getAssignedTech() != null ? order.getAssignedTech().getId() : null,
                order.getAssignedTech() != null ? order.getAssignedTech().getFullName() : null,
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getTechNotes()
        );
    }
}
