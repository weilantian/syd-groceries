package com.practice09group04.backend.shop.restful.entity;
import jakarta.persistence.*;
import lombok.*;

import java.util.Collection;
import java.util.HashSet;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String warehouseName;

    private String address;

    @OneToMany(mappedBy = "warehouse")
    private Collection<Inventory> inventories = new HashSet<>();

    @Version
    private int version;

    public Warehouse(String warehouseName, String address) {
        this.warehouseName = warehouseName;
        this.address = address;
    }
}
