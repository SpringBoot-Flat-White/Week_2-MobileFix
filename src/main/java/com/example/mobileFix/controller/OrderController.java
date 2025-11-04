package com.example.mobileFix.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.mobileFix.dto.OrderDTO;
import com.example.mobileFix.model.enums.OrderStatus;
import com.example.mobileFix.service.OrderService;

import jakarta.validation.Valid;

/**
 * REST Controller for Repair Order endpoints.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * GET /api/orders - Retrieve all orders (filtered by role)
     * Returns only user's own orders if USER role
     * Returns assigned orders if TECH role
     * Returns all orders if ADMIN role
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    /**
     * GET /api/orders/{id} - Get order by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    /**
     * GET /api/orders/status/{status} - Get orders by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('TECH', 'ADMIN')")
    public ResponseEntity<Page<OrderDTO>> getOrdersByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(orderService.getOrdersByStatus(orderStatus, pageable));
    }

    /**
     * POST /api/orders - Create a new repair order
     * Only USER role can create orders
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderDTO orderDTO) {
        OrderDTO createdOrder = orderService.createOrder(orderDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    /**
     * PUT /api/orders/{id}/assign/{techId} - Assign technician to order
     * Only ADMIN can assign technicians
     */
    @PutMapping("/{id}/assign/{techId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderDTO> assignTechnician(
            @PathVariable Long id,
            @PathVariable Long techId) {
        OrderDTO updatedOrder = orderService.assignTechnician(id, techId);
        return ResponseEntity.ok(updatedOrder);
    }

    /**
     * PUT /api/orders/{id}/status - Change order status
     * Only TECH and ADMIN can change status
     * Request body: { "status": "IN_PROGRESS", "techNotes": "optional notes" }
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('TECH', 'ADMIN')")
    public ResponseEntity<OrderDTO> changeStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String statusStr = request.get("status");
        String techNotes = request.get("techNotes");
        
        OrderStatus newStatus = OrderStatus.valueOf(statusStr.toUpperCase());
        OrderDTO updatedOrder = orderService.changeStatus(id, newStatus, techNotes);
        return ResponseEntity.ok(updatedOrder);
    }

    /**
     * DELETE /api/orders/{id} - Delete order
     * USER can delete own orders only if PENDING
     * ADMIN can delete any order
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
