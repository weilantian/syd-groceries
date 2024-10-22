package com.practice09group04.backend.shared.dto;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class Parcel {
    private Long parcelId;
    private int quantity;
}
