package com.practice09group04.backend.bank.repository;

import com.practice09group04.backend.bank.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}
