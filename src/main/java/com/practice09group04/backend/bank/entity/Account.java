package com.practice09group04.backend.bank.entity;

import jakarta.persistence.*;

@Entity
public class Account {

    @Id
    private long accountNumber;

    @Version
    private long version;

    @Column(nullable = false)
    private double balance = 0.0;

    private int pin;


    private String organizationName;
}
