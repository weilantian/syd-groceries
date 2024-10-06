package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.Inventory;
import com.practice09group04.backend.shop.restful.entity.OrderAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface OrderAllocationRepository extends JpaRepository<OrderAllocation, Long> {
    Collection<OrderAllocation> findByPurchaseOrderId(Long purchaseOrderId);
    Collection<Inventory> findInventoryByPurchaseOrderId(Long orderId);
}
