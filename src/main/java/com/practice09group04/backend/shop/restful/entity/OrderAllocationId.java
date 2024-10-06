package com.practice09group04.backend.shop.restful.entity;

import jakarta.persistence.Embeddable;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@NoArgsConstructor
@Embeddable
public class OrderAllocationId implements Serializable {
    private Long purchaseOrderId;
    private Long warehouseId;
    private Long productId;

    public OrderAllocationId(Long purchaseOrderId, Long warehouseId, Long productId) {
        this.purchaseOrderId = purchaseOrderId;
        this.warehouseId = warehouseId;
        this.productId = productId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderAllocationId orderAllocationId = (OrderAllocationId) o;
        return Objects.equals(purchaseOrderId, orderAllocationId.purchaseOrderId) &&
                Objects.equals(warehouseId, orderAllocationId.warehouseId) &&
                Objects.equals(productId, orderAllocationId.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(purchaseOrderId, warehouseId, productId);
    }
}
