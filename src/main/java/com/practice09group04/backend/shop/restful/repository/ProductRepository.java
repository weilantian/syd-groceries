package com.practice09group04.backend.shop.restful.repository;

import com.practice09group04.backend.shop.restful.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductName(String name);
}
