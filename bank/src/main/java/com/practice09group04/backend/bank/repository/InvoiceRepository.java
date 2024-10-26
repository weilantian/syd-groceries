package com.practice09group04.backend.bank.repository;

import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;


public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Collection<Invoice> findAllByOrderId(Long orderId);
    Optional<Invoice> findByOrderId(long orderId);
}
