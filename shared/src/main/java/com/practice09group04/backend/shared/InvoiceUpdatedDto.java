package com.practice09group04.backend.shared;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvoiceUpdatedDto {
    private long id;
    private long orderId;
    private INVOICE_STATUS status;
   private  String type;
}
