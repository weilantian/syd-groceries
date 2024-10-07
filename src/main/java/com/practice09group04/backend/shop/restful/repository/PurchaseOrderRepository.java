package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Integer> {

}
