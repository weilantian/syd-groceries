package com.practice09group04.backend.shared.dto;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
public class Parcel implements Serializable {
    private Long parcelId;
    private int quantity;
}
