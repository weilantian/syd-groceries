package com.practice09group04.backend.shared;

import com.practice09group04.backend.deliveryco.model.DELIVERY_STATUS;

public class EnumToStringConverter {
    public static String convertToString(DELIVERY_STATUS status){
        return switch (status){
            case UNCONFIRMED -> "UNCONFIRMED";
            case CONFIRMED -> "CONFIRMED";
            case COLLECTED -> "COLLECTED";
            case DELIVERING -> "DELIVERING";
            case DELIVERED -> "DELIVERED";
            case LOST -> "LOST";
        };
    }
}
