package com.practice09group04.backend.shop.restful.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.practice09group04.backend.shop.restful.entity.PurchaseOrder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDTO {
    private Long userId;
    private Long orderId;
    private ProductDTO product;
    private Long invoiceId;
    private boolean invoiceReady;
    private int quantity;
    private double amount;
    private String status;

    public OrderDTO(PurchaseOrder purchaseOrder) {
        this.userId = purchaseOrder.getUser().getId();
        this.orderId = purchaseOrder.getId();
        this.product = new ProductDTO(purchaseOrder.getProduct());
        this.quantity = purchaseOrder.getQuantity();
        this.amount = this.product.getPrice() * this.quantity;
        this.status = String.valueOf(purchaseOrder.getOrderStatus());
        this.invoiceId = purchaseOrder.getInvoiceId();
    }
}
