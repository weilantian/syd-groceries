package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.PurchaseOrder;
import com.practice09group04.backend.shop.restful.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Optional<PurchaseOrder> findByIdAndUser(Long id, User user);
    List<PurchaseOrder> findByUser(User user);
}
