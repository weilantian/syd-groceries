package com.practice09group04.backend.bank.repository;

import com.practice09group04.backend.bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account,Long> {

}
