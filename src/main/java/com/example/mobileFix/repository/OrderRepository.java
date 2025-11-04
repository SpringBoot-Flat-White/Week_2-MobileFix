package com.example.mobileFix.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.mobileFix.model.RepairOrder;
import com.example.mobileFix.model.User;
import com.example.mobileFix.model.enums.OrderStatus;

/**
 * Repository for RepairOrder entity.
 */
@Repository
public interface OrderRepository extends JpaRepository<RepairOrder, Long> {
    Page<RepairOrder> findByCustomer(User customer, Pageable pageable);
    Page<RepairOrder> findByAssignedTech(User assignedTech, Pageable pageable);
    Page<RepairOrder> findByStatus(OrderStatus status, Pageable pageable);
    List<RepairOrder> findByAssignedTechAndStatus(User assignedTech, OrderStatus status);
}
