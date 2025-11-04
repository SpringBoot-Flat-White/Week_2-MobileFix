package com.example.mobileFix.model.enums;

/**
 * Order status enumeration for repair order lifecycle management.
 * Valid transitions: PENDING → IN_PROGRESS → READY → DELIVERED
 *                   PENDING → CANCELED (terminal state)
 */
public enum OrderStatus {
    PENDING,      // Initial state, order created
    IN_PROGRESS,  // Technician started working on repair
    READY,        // Repair completed, awaiting pickup
    DELIVERED,    // Order delivered to customer
    CANCELED      // Order canceled (terminal state)
}
