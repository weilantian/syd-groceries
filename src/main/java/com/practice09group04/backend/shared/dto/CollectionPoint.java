package com.practice09group04.backend.shared.dto;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CollectionPoint implements Serializable {

    @Id
    private Long id;

    private String name;
    private String address;

    @ElementCollection
    private List<Parcel> parcels;
}
