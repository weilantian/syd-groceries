package com.practice09group04.backend.bank.dto;

import com.practice09group04.backend.bank.entity.Account;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDto {
    private long id;
    private double amount;
    private INVOICE_STATUS status;
    private String memo;

    private String accountName;

    public InvoiceDto(Invoice invoice) {
        this.id = invoice.getId();
        this.amount = invoice.getAmount();
        this.status = invoice.getStatus();
        this.memo = invoice.getMemo();

        Account toAccount = invoice.getToAccount();

        if (toAccount != null) {
            accountName = toAccount.getOrganizationName();
        }
    }
}
