package com.practice09group04.backend.shop.restful.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class OrderAllocation {
    @EmbeddedId
    private OrderAllocationId id;

    @ManyToOne
    @MapsId("purchaseOrderId")
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @ManyToOne
    @MapsId("warehouseId")
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @ManyToOne
    @MapsId("productId")
    @JoinColumn(name = "product_id")
    private Product product;

    private int quantity;

    @Version
    private Integer version;

    public OrderAllocation(PurchaseOrder purchaseOrder, Inventory inventory, int quantity) {
        this.id = new OrderAllocationId(purchaseOrder.getId(),
                inventory.getWarehouse().getId(), purchaseOrder.getProduct().getId());
        this.purchaseOrder = purchaseOrder;
        this.warehouse = inventory.getWarehouse();
        this.product = inventory.getProduct();
        this.quantity = quantity;
    }
}
