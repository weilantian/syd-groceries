package com.practice09group04.backend.shared;

import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.Queue;

@Configuration
public class RabbitMqConfiguration {

    //Inner services queues, for managing order, warehouse and more.

    public final static String CREATE_INVOICE_QUEUE = "create_invoice_queue";
    public final static String CREATE_INVOICE_RESPONSE_QUEUE = "create_invoice_response_queue";

    public final static String INVOICE_UPDATE_QUEUE = "invoice_update_queue";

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
    Queue createInvoiceQueue() {
        return QueueBuilder.nonDurable(CREATE_INVOICE_QUEUE).autoDelete().build();
    }

    @Bean
    Queue createInvoiceResponseQueue() {
        return QueueBuilder.nonDurable(CREATE_INVOICE_RESPONSE_QUEUE).build();
    }

    @Bean
    Queue authResponseQueue() {
        return QueueBuilder.nonDurable(AUTH_RESPONSE_QUEUE).autoDelete().build();
    }

    @Bean
    Queue invoiceUpdateQueue() {
        return QueueBuilder.nonDurable(INVOICE_UPDATE_QUEUE).build();
    }
}
