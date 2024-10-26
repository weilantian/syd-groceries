package com.practice09group04.backend.bank.repository;

import com.practice09group04.backend.bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account,Long> {
    Optional<Account> findByAccountNumber(Long accountNumber);
}
