package com.practice09group04.backend.bank.service;

import com.practice09group04.backend.bank.dto.PaymentDto;
import com.practice09group04.backend.bank.dto.PaymentResultDto;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.bank.entity.TransactionRecord;
import com.practice09group04.backend.bank.errors.InvoiceNotPayableException;
import com.practice09group04.backend.bank.repository.TransactionRecordRepository;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import com.practice09group04.backend.bank.repository.InvoiceRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final InvoiceRepository invoiceRepository;
    private final TransactionRecordService transactionRecordService;
    private final InvoiceService invoiceService;
    RabbitTemplate rabbitTemplate;
    private final TransactionRecordRepository transactionRecordRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public PaymentService(InvoiceRepository invoiceRepository, TransactionRecordService transactionRecordService,
                          InvoiceService invoiceService,
                          EntityManager entityManager,
                          RabbitTemplate rabbitTemplate,
                          TransactionRecordRepository transactionRecordRepository) {
        this.invoiceRepository = invoiceRepository;
        this.transactionRecordService = transactionRecordService;
        this.invoiceService = invoiceService;
        this.entityManager = entityManager;
        this.rabbitTemplate = rabbitTemplate;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    @Transactional
    public PaymentResultDto authorizePaymentForInvoice(PaymentDto paymentDto) {
        //Check if the payment is payable

        PaymentResultDto paymentResultDto = new PaymentResultDto();


        try {
            Invoice invoice = invoiceRepository.findById(paymentDto.getInvoiceId()).orElseThrow();

            if (invoice.getStatus() != INVOICE_STATUS.AWAITING_PAYMENT) {
                throw new InvoiceNotPayableException();
            }

            TransactionRecord record =  transactionRecordService.performTransaction(
                    paymentDto.getAccount_number(),
                    invoice.getToAccount().getAccountNumber(),
                    invoice.getAmount(),
                    paymentDto.getPin(),
                    invoice.getMemo()
            );

            if (record == null) {
                throw new RuntimeException();
            }

            invoiceService.updateInvoiceStatus(
                    invoice.getId(),
                    INVOICE_STATUS.PAID,
                    record
            );

            paymentResultDto.setSuccess(true);
            paymentResultDto.setMessage("Payment has been made successful.");
        } catch (Exception e) {
            paymentResultDto.setSuccess(false);
            paymentResultDto.setMessage(e.getMessage());
        }

        return paymentResultDto;
    }

}
