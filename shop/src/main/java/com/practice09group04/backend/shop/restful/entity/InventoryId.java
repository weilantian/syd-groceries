package com.practice09group04.backend.shop.restful.entity;

import jakarta.persistence.Embeddable;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@NoArgsConstructor
@Embeddable
public class InventoryId implements Serializable {
    private Long warehouseId;

    private Long productId;

    public InventoryId(Long warehouseId, Long productId) {
        this.warehouseId = warehouseId;
        this.productId = productId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryId inventoryId = (InventoryId) o;
        return Objects.equals(warehouseId, inventoryId.warehouseId) &&
                Objects.equals(productId, inventoryId.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(warehouseId, productId);
    }
}
