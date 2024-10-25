package com.practice09group04.backend.shop.restful.service;

import com.practice09group04.backend.shop.restful.dto.ProductDTO;
import com.practice09group04.backend.shop.restful.entity.Product;
import com.practice09group04.backend.shop.restful.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public List<ProductDTO> getAllProducts() {
        List<Product> products = productRepository.findAll();
        List<ProductDTO> productDTOs = new ArrayList<>();
        products.forEach(product -> productDTOs.add(new ProductDTO(product)));
        return productDTOs;
    }
}
