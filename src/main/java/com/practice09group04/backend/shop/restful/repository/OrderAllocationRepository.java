package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.OrderAllocation;
import com.practice09group04.backend.shop.restful.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface OrderAllocationRepository extends JpaRepository<OrderAllocation, Long> {
    Collection<OrderAllocation> findByPurchaseOrder(PurchaseOrder order);
}
