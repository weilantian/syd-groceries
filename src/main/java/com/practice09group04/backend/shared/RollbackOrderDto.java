package com.practice09group04.backend.shared;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class RollbackOrderDto {
    private int userId;
    private int orderId;
}
