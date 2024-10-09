package com.practice09group04.backend.bank.service;

import com.practice09group04.backend.bank.dto.InvoiceDto;
import com.practice09group04.backend.bank.entity.Account;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.bank.model.INVOICE_STATUS;
import com.practice09group04.backend.bank.repository.AccountRepository;
import com.practice09group04.backend.bank.repository.InvoiceRepository;
import com.practice09group04.backend.shared.CreateInvoiceMessageDto;
import com.practice09group04.backend.shared.InvoiceCreateResponseDto;
import com.practice09group04.backend.shared.JsonParser;
import com.practice09group04.backend.shop.restful.RabbitMqConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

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

    public InvoiceDto getInvoice(long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElseThrow();

        InvoiceDto invoiceDto = new InvoiceDto(invoice);

        return invoiceDto;
    }

}
