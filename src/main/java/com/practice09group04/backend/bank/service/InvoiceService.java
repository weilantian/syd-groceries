package com.practice09group04.backend.bank.service;

import com.practice09group04.backend.bank.dto.InvoiceDto;
import com.practice09group04.backend.bank.dto.PaymentDto;
import com.practice09group04.backend.bank.entity.Account;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.bank.entity.TransactionRecord;
import com.practice09group04.backend.bank.model.INVOICE_STATUS;
import com.practice09group04.backend.bank.repository.AccountRepository;
import com.practice09group04.backend.bank.repository.InvoiceRepository;
import com.practice09group04.backend.shared.*;
import com.practice09group04.backend.shop.restful.error.RollbackFailedException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceService {


    RabbitTemplate rabbitTemplate;
    InvoiceRepository invoiceRepository;
    AccountRepository accountRepository;

    Logger logger = LoggerFactory.getLogger(InvoiceService.class);

    public InvoiceService(InvoiceRepository invoiceRepository,RabbitTemplate rabbitTemplate, AccountRepository accountRepository) {
        this.invoiceRepository = invoiceRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.accountRepository = accountRepository;
    }

    @Transactional
    @RabbitListener(queues = RabbitMqConfiguration.CREATE_INVOICE_QUEUE)
    public void createInvoice(Message message) {
      CreateInvoiceMessageDto invoiceMessageDto = JsonParser
              .mapToObject(new String(message.getBody()), CreateInvoiceMessageDto.class);

      Account toAccount = accountRepository.getReferenceById(invoiceMessageDto.getToAccountId());

      Invoice invoice = Invoice.builder()
              .memo(invoiceMessageDto.getMemo())
              .toAccount(toAccount)
              .status(INVOICE_STATUS.AWAITING_PAYMENT)
              .amount(invoiceMessageDto.getAmount())
              .orderId(invoiceMessageDto.getOrderId())
              .build();

      invoice =  invoiceRepository.save(invoice);

      //Send the encoded payment link back to the store.

//        String paymentURL = "http://localhost:8081/payment/pay/"+invoice.getId();

        InvoiceCreateResponseDto invoiceCreateResponseDto =
                new InvoiceCreateResponseDto(invoice.getId(),invoice.getOrderId(),true);

        String encodedMessage = JsonParser.mapToJson(invoiceCreateResponseDto);

        logger.info("INVOICE_RAISED, Invoice Detail:"+encodedMessage);

        rabbitTemplate.send(RabbitMqConfiguration.CREATE_INVOICE_RESPONSE_QUEUE,"",new Message(encodedMessage.getBytes()));

    }

    @Transactional(propagation= Propagation.REQUIRES_NEW)
    public void updateInvoiceStatus(long invoiceId, INVOICE_STATUS status, TransactionRecord transactionRecord) {
        Invoice invoice = invoiceRepository.getReferenceById(invoiceId);
        invoice.setStatus(status);

        if (transactionRecord!=null) {
            invoice.setTransactionRecord(transactionRecord);
        }

        invoice = invoiceRepository.save(invoice);

        //We have to notify the store

        InvoiceUpdatedDto invoiceUpdatedDto = new InvoiceUpdatedDto(invoice.getId(),invoice.getOrderId(),status);
        String encodedMessage = JsonParser.mapToJson(invoiceUpdatedDto);

        logger.info("INVOICE_RAISED, Invoice Detail:"+encodedMessage);

        rabbitTemplate.send(RabbitMqConfiguration.INVOICE_UPDATE_QUEUE,"",new Message(encodedMessage.getBytes()));
    }

    @Transactional
    public void rollbackInvoice(Message message) throws RollbackFailedException {



        try {
            RollbackInvoiceDto rollbackInvoiceDto = JsonParser.mapToObject(new String(message.getBody()),
                    RollbackInvoiceDto.class);

            //Check if there is any payment request that is not successfully paid, if the payment

            for (Invoice invoice : invoiceRepository.findAllByOrderId(
                    rollbackInvoiceDto.getOrderId()
            )) {
                switch (invoice.getStatus()) {
                    case AWAITING_PAYMENT:
                        invoice.setStatus(INVOICE_STATUS.CANCELLED);
                        break;
                    case PAID:
                        //TODO: If the request if paid, we have to give back user's money?
                    default:
                        break;
                }

                invoiceRepository.save(invoice);
            }

        } catch (Exception e) {
            throw new RollbackFailedException();
        }
    }

    public InvoiceDto getInvoice(long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElseThrow();

        InvoiceDto invoiceDto = new InvoiceDto(invoice);

        return invoiceDto;
    }

}
