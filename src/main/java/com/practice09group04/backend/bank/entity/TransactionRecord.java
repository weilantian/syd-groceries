package com.practice09group04.backend.bank.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class TransactionRecord {

    @Id
    @GeneratedValue
    private long id;

    @ManyToOne
    @JoinColumn
    private Account toAccount;

    @ManyToOne
    @JoinColumn
    private Account fromAccount;

    @Version
    private int version;

    @Column(nullable = false)
    private Double amount;

    private String memo;

    @Column(nullable = false)
    private LocalDateTime time;

    private long orderId;

}
