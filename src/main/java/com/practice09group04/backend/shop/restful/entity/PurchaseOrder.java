package com.practice09group04.backend.shop.restful.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.HashSet;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn
    private User user;

    @OneToOne
    @JoinColumn
    private Product product;

    @OneToMany(mappedBy = "purchaseOrder")
    private Collection<OrderAllocation> orderAllocations = new HashSet<>();

    private int quantity;

    private OrderStatus orderStatus;

    private long invoiceId;

    @Version
    private int version;

    public PurchaseOrder(User user, Product product, int quantity, OrderStatus orderStatus) {
        this.user = user;
        this.product = product;
        this.quantity = quantity;
        this.orderStatus = orderStatus;
    }

    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }
}
