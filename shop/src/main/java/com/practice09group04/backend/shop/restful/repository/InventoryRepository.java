package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.Inventory;
import com.practice09group04.backend.shop.restful.entity.Product;
import com.practice09group04.backend.shop.restful.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Collection<Inventory> findByProductIdOrderByQuantityDesc(Long productId);
    Optional<Inventory> findByWarehouseAndProduct(Warehouse warehouse, Product product);
}
