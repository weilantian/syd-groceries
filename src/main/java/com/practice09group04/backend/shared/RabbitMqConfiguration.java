package com.practice09group04.backend.shared;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfiguration {

    //Inner services queues, for managing order, warehouse and more.

    // The queue use to request for invoice related operations
    public static final String INVOICE_EXCHANGE = "invoice-exchange";
    public static final String CREATE_INVOICE_QUEUE = "invoice-create-queue";
    public static final String UPDATE_INVOICE_QUEUE = "invoice-update-queue";
    public static final String DELETE_INVOICE_QUEUE = "invoice-delete-queue";
    public static final String INVOICE_UPDATED_QUEUE = "invoice-updated-queue";


    public final static String ORDER_QUEUE = "order_queue";
    public final static String ORDER_RESPONSE_QUEUE = "order_response_queue";

    public final static String WAREHOUSE_QUEUE = "warehouse_queue";
    public final static String WAREHOUSE_RESPONSE_QUEUE = "warehouse_response_queue";

    public final static String AUTH_QUEUE = "auth_queue";
    public final static String AUTH_RESPONSE_QUEUE = "auth_response_queue";


    @Bean
    Queue authQueue() {
        return QueueBuilder.nonDurable(AUTH_QUEUE).autoDelete().build();
    }

    @Bean
    public DirectExchange invoiceExchange() {
        return new DirectExchange(INVOICE_EXCHANGE);
    }

    @Bean
    public Queue invoiceCreateQueue() {
        return QueueBuilder.nonDurable(CREATE_INVOICE_QUEUE).build();
    }

    @Bean
    public Queue invoiceUpdateQueue() {
        return QueueBuilder.nonDurable(UPDATE_INVOICE_QUEUE).build();
    }

    @Bean
    public Queue invoiceDeleteQueue() {
        return QueueBuilder.nonDurable(DELETE_INVOICE_QUEUE).build();
    }

    @Bean
    public Queue invoiceUpdatedQueue() {
        return QueueBuilder.nonDurable(INVOICE_UPDATED_QUEUE).build();
    }

    @Bean Binding createInvoiceBinding(Queue invoiceCreateQueue, DirectExchange invoiceExchange) {
        return BindingBuilder.bind(invoiceCreateQueue).to(invoiceExchange).with("create");
    }

    @Bean Binding updateInvoiceBinding(Queue invoiceUpdateQueue, DirectExchange invoiceExchange) {
        return BindingBuilder.bind(invoiceUpdateQueue).to(invoiceExchange).with("update");
    }

    @Bean Binding deleteInvoiceBinding(Queue invoiceDeleteQueue, DirectExchange invoiceExchange) {
        return BindingBuilder.bind(invoiceDeleteQueue).to(invoiceExchange).with("delete");
    }

    @Bean Binding invoiceUpdatedBinding(Queue invoiceUpdatedQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(invoiceUpdatedQueue).to(orderExchange).with("updated");
    }
}
