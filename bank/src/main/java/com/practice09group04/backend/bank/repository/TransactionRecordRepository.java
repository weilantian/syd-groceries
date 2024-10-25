package com.practice09group04.backend.bank.repository;

import com.practice09group04.backend.bank.entity.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
}
