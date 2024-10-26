package com.practice09group04.backend.bank.entity;

import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Invoice {

    @Id
    @GeneratedValue
    private long id;

    private double amount;

    //This unique id is mapped to the purchase order under the shop system
    @Column(nullable = false)
    private long orderId;

    @Enumerated(EnumType.ORDINAL)
    private INVOICE_STATUS status;

    //This is for user to understand the user under store system who were requested for the payment
    //e.g. Shop System User - ID 001 - Order xxx.
    private String memo;

    //BE CAREFUL WITH SENDING IT BACK TO USER!!, the account contains the PIN that authorizes the payment
    @ManyToOne
    @JoinColumn
    private Account toAccount;

    @OneToOne
    @JoinColumn
    private TransactionRecord transactionRecord;

    @Version
    private long version;
}
