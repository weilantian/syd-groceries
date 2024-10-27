package com.practice09group04.backend.bank.service;

import com.practice09group04.backend.bank.dto.InvoiceDto;
import com.practice09group04.backend.bank.dto.PaymentDto;
import com.practice09group04.backend.bank.entity.Account;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.bank.entity.TransactionRecord;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import com.practice09group04.backend.bank.repository.AccountRepository;
import com.practice09group04.backend.bank.repository.InvoiceRepository;
import com.practice09group04.backend.shared.*;



import com.practice09group04.backend.shared.error.RollbackFailedException;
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
    private final TransactionRecordService transactionRecordService;

    Logger logger = LoggerFactory.getLogger(InvoiceService.class);

    public InvoiceService(InvoiceRepository invoiceRepository,RabbitTemplate rabbitTemplate, AccountRepository accountRepository, TransactionRecordService transactionRecordService) {
        this.invoiceRepository = invoiceRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.accountRepository = accountRepository;
        this.transactionRecordService = transactionRecordService;
    }

    @Transactional
    @RabbitListener(queues = RabbitMqConfiguration.CREATE_INVOICE_QUEUE)
    public void createInvoice(Message message) {
      InvoiceOperationMessageDto invoiceMessageDto = JsonParser
              .mapToObject(new String(message.getBody()), InvoiceOperationMessageDto.class);

      try {
          Account toAccount = accountRepository.getReferenceById(invoiceMessageDto.getToAccountId());
          Invoice invoice = Invoice.builder()
                  .memo(invoiceMessageDto.getMemo())
                  .toAccount(toAccount)
                  .status(INVOICE_STATUS.AWAITING_PAYMENT)
                  .amount(invoiceMessageDto.getAmount())
                  .orderId(invoiceMessageDto.getOrderId())
                  .build();

          invoice =  invoiceRepository.save(invoice);

          InvoiceUpdatedDto invoiceCreateResponseDto = InvoiceUpdatedDto.builder()
                  .id(invoice.getId())
                  .status(invoice.getStatus())
                  .orderId(invoice.getOrderId())
                  .type("created")
                  .build();

          String encodedMessage = JsonParser.mapToJson(invoiceCreateResponseDto);

          logger.info("INVOICE_RAISED, Invoice Detail:"+encodedMessage);

          rabbitTemplate.send(RabbitMqConfiguration.INVOICE_EXCHANGE,"updated",new Message(encodedMessage.getBytes()));
      } catch (Exception e) {
          logger.warn("Fail to create invoice", e);
          logger.warn("Send message to rollback the order");

          InvoiceUpdatedDto invoiceCreateResponseDto = InvoiceUpdatedDto.builder()
                  .id(0L)
                  .status(INVOICE_STATUS.CANCELLED)
                  .orderId(invoiceMessageDto.getOrderId())
                  .type("create-error")
                  .build();

          String encodedMessage = JsonParser.mapToJson(invoiceCreateResponseDto);
          logger.info("INVOICE_FAILED, Rollback Order Detail:" + encodedMessage);

          rabbitTemplate.send(RabbitMqConfiguration.INVOICE_EXCHANGE, "updated", new Message(encodedMessage.getBytes()));
      }
    }

    @RabbitListener(queues = RabbitMqConfiguration.DELETE_INVOICE_QUEUE)
    public void cancelInvoiceMessage(Message message) {
        InvoiceOperationMessageDto invoiceMessageDto = JsonParser
                .mapToObject(new String(message.getBody()), InvoiceOperationMessageDto.class);

        Invoice invoice = invoiceRepository.findByOrderId(invoiceMessageDto.getOrderId()).orElseThrow();

        if (invoice.getStatus() == INVOICE_STATUS.AWAITING_PAYMENT) {

            invoice.setStatus(INVOICE_STATUS.CANCELLED);
            invoice = invoiceRepository.save(invoice);

            InvoiceUpdatedDto invoiceUpdatedDto = InvoiceUpdatedDto.builder()
                    .id(invoice.getId())
                    .status(INVOICE_STATUS.CANCELLED)
                    .orderId(invoice.getOrderId())
                    .type("deleted")
                    .build();

            String encodedMessage = JsonParser.mapToJson(invoiceUpdatedDto);
            rabbitTemplate.send(RabbitMqConfiguration.DELAYED_EXCHANGE, "rollback", new Message(encodedMessage.getBytes()));

            logger.info("Invoice deleted for order: " + invoice.getOrderId());
        } else {
            logger.info("Invoice not deleted as it's not in AWAITING_PAYMENT status. Order ID: " + invoice.getOrderId());
        }
    }

    @Transactional()
    public void updateInvoiceStatus(long invoiceId, INVOICE_STATUS status, TransactionRecord transactionRecord) {



        Invoice invoice = invoiceRepository.getReferenceById(invoiceId);
        invoice.setStatus(status);

        if (transactionRecord!=null) {
            invoice.setTransactionRecord(transactionRecord);
        }

        invoice = invoiceRepository.save(invoice);

        //We have to notify the store



        InvoiceUpdatedDto invoiceUpdatedDto = new InvoiceUpdatedDto(invoice.getId(),invoice.getOrderId(),status,"updated");
        String encodedMessage = JsonParser.mapToJson(invoiceUpdatedDto);

        logger.info("INVOICE_RAISED, Invoice Detail:"+encodedMessage);

        rabbitTemplate.send(RabbitMqConfiguration.INVOICE_EXCHANGE,"updated",new Message(encodedMessage.getBytes()));
    }

    @RabbitListener(queues = RabbitMqConfiguration.INVOICE_ROLLBACK_QUEUE)
    @Transactional
    public void authorizeRefundForInvoice(Message message) {
        InvoiceOperationMessageDto invoiceMessageDto = JsonParser
                .mapToObject(new String(message.getBody()), InvoiceOperationMessageDto.class);

        Invoice invoice = invoiceRepository.findByOrderId(invoiceMessageDto.getOrderId()).orElseThrow();
        logger.warn("Start refund Invoice Id {}, OrderId {}", invoiceMessageDto.getInvoiceId(), invoiceMessageDto.getOrderId());
        Long orderId = invoice.getOrderId();

        if (invoice.getStatus() == INVOICE_STATUS.PAID) {
            TransactionRecord transactionRecord = invoice.getTransactionRecord();
            Long fromAccountNumber = transactionRecord.getToAccount().getAccountNumber();
            Long toAccountNumber = transactionRecord.getFromAccount().getAccountNumber();

            TransactionRecord refundRecord =  transactionRecordService.performRollbackTransaction(
                    fromAccountNumber,
                    toAccountNumber,
                    transactionRecord.getAmount(),
                    invoice.getMemo()
            );

            if (refundRecord == null) {
                logger.error("Failed to refund transaction record for the order {}", orderId);
                return;
            }

            invoice.setStatus(INVOICE_STATUS.REFUND);
            invoice = invoiceRepository.save(invoice);

            InvoiceUpdatedDto invoiceUpdatedDto = InvoiceUpdatedDto.builder()
                    .id(invoice.getId())
                    .status(invoice.getStatus())
                    .orderId(invoice.getOrderId())
                    .type("refund")
                    .build();

            String encodedMessage = JsonParser.mapToJson(invoiceUpdatedDto);

            logger.info("INVOICE REFUND, Invoice Detail:"+encodedMessage);

            rabbitTemplate.send(RabbitMqConfiguration.INVOICE_EXCHANGE,"updated",new Message(encodedMessage.getBytes()));
        } else {
            logger.warn("Not pay for order " + invoiceMessageDto.getOrderId() + ", stop rollback the invoice");
        }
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
