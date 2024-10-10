package com.practice09group04.backend.bank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Account {

    @Id
    private long accountNumber;

    @Version
    private long version;

    @Column(nullable = false)
    private double balance = 0.0;

    private String pin;


    private String organizationName;

    public void modifyBalance(Double amount) {
        this.balance = this.balance + amount;
    }
}
