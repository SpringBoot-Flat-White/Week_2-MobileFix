package com.example.mobileFix.dto;

import java.time.LocalDateTime;

import com.example.mobileFix.model.enums.OrderStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for RepairOrder entity.
 */
public class OrderDTO {
    private Long id;
    
    @NotNull(message = "Device ID is required")
    private Long deviceId;
    
    private String deviceDisplay;
    
    @NotBlank(message = "Issue description is required")
    @Size(min = 10, max = 1000, message = "Issue description must be between 10 and 1000 characters")
    private String issueDescription;
    
    private OrderStatus status;
    private Long customerId;
    private String customerName;
    private Long assignedTechId;
    private String assignedTechName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String techNotes;

    // Constructors
    public OrderDTO() {}

    public OrderDTO(Long id, Long deviceId, String deviceDisplay, String issueDescription, 
                   OrderStatus status, Long customerId, String customerName, Long assignedTechId, 
                   String assignedTechName, LocalDateTime createdAt, LocalDateTime updatedAt, String techNotes) {
        this.id = id;
        this.deviceId = deviceId;
        this.deviceDisplay = deviceDisplay;
        this.issueDescription = issueDescription;
        this.status = status;
        this.customerId = customerId;
        this.customerName = customerName;
        this.assignedTechId = assignedTechId;
        this.assignedTechName = assignedTechName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.techNotes = techNotes;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceDisplay() {
        return deviceDisplay;
    }

    public void setDeviceDisplay(String deviceDisplay) {
        this.deviceDisplay = deviceDisplay;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Long getAssignedTechId() {
        return assignedTechId;
    }

    public void setAssignedTechId(Long assignedTechId) {
        this.assignedTechId = assignedTechId;
    }

    public String getAssignedTechName() {
        return assignedTechName;
    }

    public void setAssignedTechName(String assignedTechName) {
        this.assignedTechName = assignedTechName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getTechNotes() {
        return techNotes;
    }

    public void setTechNotes(String techNotes) {
        this.techNotes = techNotes;
    }
}
