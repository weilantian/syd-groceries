package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Collection<Inventory> findByProductIdOrderByQuantityDesc(Long productId);
}
