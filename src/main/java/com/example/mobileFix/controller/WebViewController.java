package com.example.mobileFix.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.mobileFix.dto.DeviceDTO;
import com.example.mobileFix.dto.OrderDTO;
import com.example.mobileFix.dto.UserDTO;
import com.example.mobileFix.model.enums.OrderStatus;
import com.example.mobileFix.service.DeviceService;
import com.example.mobileFix.service.OrderService;
import com.example.mobileFix.service.UserService;

/**
 * Web Controller for rendering Thymeleaf views
 * Handles page rendering for orders, devices, and users management
 */
@Controller
@RequestMapping("")
public class WebViewController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    // ==================== ORDERS VIEWS ====================

    /**
     * Display orders list page
     */
    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public String ordersPage(
            @RequestParam(required = false) String status,
            Model model) {
        try {
            Pageable pageable = PageRequest.of(0, 100);
            List<OrderDTO> orders;
            
            if (status != null && !status.isEmpty()) {
                OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                orders = orderService.getOrdersByStatus(orderStatus, pageable).getContent();
            } else {
                orders = orderService.getAllOrders(pageable).getContent();
            }
            
            model.addAttribute("orders", orders);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading orders: " + e.getMessage());
            model.addAttribute("orders", List.of());
        }
        return "orders";
    }

    /**
     * Display order creation form
     */
    @GetMapping("/orders/create")
    @PreAuthorize("hasRole('USER')")
    public String createOrderPage(Model model) {
        try {
            List<DeviceDTO> devices = deviceService.getAllDevices(null).getContent();
            model.addAttribute("devices", devices);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading devices: " + e.getMessage());
            model.addAttribute("devices", List.of());
        }
        return "order-form";
    }

    /**
     * Handle order creation form submission
     */
    @PostMapping("/orders/create")
    @PreAuthorize("hasRole('USER')")
    public String createOrder(
            @RequestParam("deviceId") Long deviceId,
            @RequestParam("issueDescription") String issueDescription,
            RedirectAttributes redirectAttributes) {
        try {
            OrderDTO orderDTO = new OrderDTO();
            orderDTO.setDeviceId(deviceId);
            orderDTO.setIssueDescription(issueDescription);
            orderService.createOrder(orderDTO);
            redirectAttributes.addFlashAttribute("success", "Order created successfully!");
            return "redirect:/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating order: " + e.getMessage());
            return "redirect:/orders/create";
        }
    }

    /**
     * Display order detail page
     */
    @GetMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public String orderDetailPage(@PathVariable Long id, Model model) {
        try {
            OrderDTO order = orderService.getOrderById(id);
            model.addAttribute("order", order);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading order: " + e.getMessage());
        }
        return "order-detail";
    }

    /**
     * Display order edit page
     */
    @GetMapping("/orders/{id}/edit")
    @PreAuthorize("hasAnyRole('TECH', 'ADMIN')")
    public String editOrderPage(@PathVariable Long id, Model model) {
        try {
            OrderDTO order = orderService.getOrderById(id);
            model.addAttribute("order", order);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading order: " + e.getMessage());
        }
        return "order-edit";
    }

    // ==================== DEVICES VIEWS ====================

    /**
     * Display devices list page
     */
    @GetMapping("/devices")
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public String devicesPage(Model model) {
        try {
            List<DeviceDTO> devices = deviceService.getAllDevices(null).getContent();
            model.addAttribute("devices", devices);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading devices: " + e.getMessage());
            model.addAttribute("devices", List.of());
        }
        return "devices";
    }

    /**
     * Display device creation form
     */
    @GetMapping("/devices/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createDevicePage() {
        return "device-form";
    }

    /**
     * Display device detail page
     */
    @GetMapping("/devices/{id}")
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public String deviceDetailPage(@PathVariable Long id, Model model) {
        try {
            DeviceDTO device = deviceService.getDeviceById(id);
            model.addAttribute("device", device);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading device: " + e.getMessage());
        }
        return "device-detail";
    }

    /**
     * Display device edit page
     */
    @GetMapping("/devices/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editDevicePage(@PathVariable Long id, Model model) {
        try {
            DeviceDTO device = deviceService.getDeviceById(id);
            model.addAttribute("device", device);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading device: " + e.getMessage());
        }
        return "device-edit";
    }

    // ==================== USERS VIEWS ====================

    /**
     * Display users list page (Admin only)
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String usersPage(Model model) {
        try {
            Pageable pageable = PageRequest.of(0, 100);
            List<UserDTO> users = userService.getAllUsers(pageable).getContent();
            model.addAttribute("users", users);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading users: " + e.getMessage());
            model.addAttribute("users", List.of());
        }
        return "users";
    }

    /**
     * Display user creation form (Admin only)
     */
    @GetMapping("/users/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createUserPage() {
        return "user-form";
    }

    /**
     * Display user detail page (Admin only)
     */
    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String userDetailPage(@PathVariable Long id, Model model) {
        try {
            UserDTO user = userService.getUserById(id);
            model.addAttribute("user", user);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading user: " + e.getMessage());
        }
        return "user-detail";
    }

    /**
     * Display user edit page (Admin only)
     */
    @GetMapping("/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editUserPage(@PathVariable Long id, Model model) {
        try {
            UserDTO user = userService.getUserById(id);
            model.addAttribute("user", user);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading user: " + e.getMessage());
        }
        return "user-edit";
    }

    /**
     * Handle order deletion
     */
    @GetMapping("/orders/{id}/delete")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String deleteOrder(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return "redirect:/orders?success=Order deleted successfully";
        } catch (Exception e) {
            return "redirect:/orders?error=Error deleting order: " + e.getMessage();
        }
    }

    /**
     * Handle device deletion
     */
    @GetMapping("/devices/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteDevice(@PathVariable Long id) {
        try {
            deviceService.deleteDevice(id);
            return "redirect:/devices?success=Device deleted successfully";
        } catch (Exception e) {
            return "redirect:/devices?error=Error deleting device: " + e.getMessage();
        }
    }

    /**
     * Handle user deletion
     */
    @GetMapping("/users/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return "redirect:/users?success=User deleted successfully";
        } catch (Exception e) {
            return "redirect:/users?error=Error deleting user: " + e.getMessage();
        }
    }
}
