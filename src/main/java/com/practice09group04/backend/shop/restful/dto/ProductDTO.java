package com.practice09group04.backend.shop.restful.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.practice09group04.backend.shop.restful.entity.Product;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private double price;

    public ProductDTO(Product product) {
        this.id = product.getId();
        this.name = product.getProductName();
        this.description = product.getDescription();
        this.price = product.getPrice();
    }
}
