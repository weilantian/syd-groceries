package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    Optional<Warehouse> findByWarehouseName(String name);
}
