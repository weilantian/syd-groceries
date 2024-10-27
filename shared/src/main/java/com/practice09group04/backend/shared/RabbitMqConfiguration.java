package com.practice09group04.backend.shared;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMqConfiguration {

    //Inner services queues, for managing order, warehouse and more.

    // The queue use to request for invoice related operations
    public static final String INVOICE_EXCHANGE = "invoice-exchange";
    public static final String CREATE_INVOICE_QUEUE = "invoice-create-queue";
    public static final String UPDATE_INVOICE_QUEUE = "invoice-update-queue";
    public static final String DELETE_INVOICE_QUEUE = "invoice-delete-queue";
    public static final String INVOICE_UPDATED_QUEUE = "invoice-updated-queue";
    public static final String INVOICE_ROLLBACK_QUEUE = "invoice-rollback-queue";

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

    @Bean(name = "invoiceExchange")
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

    @Bean
    public Queue invoiceRollbackQueue() {
        return QueueBuilder.nonDurable(INVOICE_ROLLBACK_QUEUE).build();
    }

    @Bean Binding createInvoiceBinding(Queue invoiceCreateQueue, @Qualifier("invoiceExchange") DirectExchange invoiceExchange) {
        return BindingBuilder.bind(invoiceCreateQueue).to(invoiceExchange).with("create");
    }

    @Bean Binding updateInvoiceBinding(Queue invoiceUpdateQueue, @Qualifier("invoiceExchange") DirectExchange invoiceExchange) {
        return BindingBuilder.bind(invoiceUpdateQueue).to(invoiceExchange).with("update");
    }

    @Bean Binding deleteInvoiceBinding(Queue invoiceDeleteQueue, @Qualifier("invoiceExchange") DirectExchange invoiceExchange) {
        return BindingBuilder.bind(invoiceDeleteQueue).to(invoiceExchange).with("delete");
    }

    @Bean Binding invoiceUpdatedBinding(Queue invoiceUpdatedQueue, @Qualifier("invoiceExchange") DirectExchange orderExchange) {
        return BindingBuilder.bind(invoiceUpdatedQueue).to(orderExchange).with("updated");
    }

    @Bean Binding invoiceRollbackBinding(Queue invoiceRollbackQueue, @Qualifier("invoiceExchange") DirectExchange invoiceExchange) {
        return BindingBuilder.bind(invoiceRollbackQueue).to(invoiceExchange).with("rollback");
    }


    // DeliveryCo related RabbitMQ configurations

    // Delivery request related queues
    public static final String DELIVERY_EXCHANGE = "delivery-exchange";
    public static final String DELIVERY_REQUEST_QUEUE = "delivery-request-queue";
    public static final String DELIVERY_STATUS_QUEUE = "delivery-status-queue";
    public static final String DELIVERY_LOST_QUEUE = "delivery-lost-queue";

    // EmailService related queue
    public static final String EMAIL_NOTIFICATION_QUEUE = "email-notification-queue";

    @Bean(name = "deliveryExchange")
    public DirectExchange deliveryExchange(){
        return new DirectExchange(DELIVERY_EXCHANGE);
    }

    @Bean
    public Queue deliveryRequestQueue() {
        return QueueBuilder.durable(DELIVERY_REQUEST_QUEUE).build();
    }

    @Bean
    public Queue deliveryStatusQueue() {
        return QueueBuilder.durable(DELIVERY_STATUS_QUEUE).build();
    }

    @Bean
    public Queue deliveryLostQueue(){
        return QueueBuilder.durable(DELIVERY_LOST_QUEUE).build();
    }

    @Bean
    public Queue emailNotificationQueue() {
        return QueueBuilder.durable(EMAIL_NOTIFICATION_QUEUE).build();
    }

    @Bean
    Binding deliveryStatusBinding(Queue deliveryStatusQueue, @Qualifier("deliveryExchange") DirectExchange deliveryExchange) {
        return BindingBuilder.bind(deliveryStatusQueue).to(deliveryExchange).with("delivery-status");
    }

    @Bean
    Binding deliveryRequestBinding(Queue deliveryRequestQueue, @Qualifier("deliveryExchange") DirectExchange deliveryExchange) {
        return BindingBuilder.bind(deliveryRequestQueue).to(deliveryExchange).with("delivery-request");
    }

    @Bean
    Binding deliveryLostBinding(Queue deliveryLostQueue, @Qualifier("deliveryExchange") DirectExchange deliveryExchange) {
        return BindingBuilder.bind(deliveryLostQueue).to(deliveryExchange).with("delivery-lost");
    }

    @Bean
    Binding emailNotificationBinding(Queue emailNotificationQueue, @Qualifier("deliveryExchange") DirectExchange directExchange) {
        return BindingBuilder.bind(emailNotificationQueue).to(directExchange).with("email-notification");
    }

    public static final String DELAYED_EXCHANGE = "delayed-exchange";
    public static final String CANCEL_QUEUE = "cancel-queue";
    public static final String ROLLBACK_QUEUE = "rollback-queue";

    @Bean
    public Queue rollbackQueue() {
        return QueueBuilder.durable(ROLLBACK_QUEUE).build();
    }

    @Bean
    public Queue cancelQueue() {
        return QueueBuilder.durable(CANCEL_QUEUE).build();
    }

    @Bean
    public CustomExchange delayedExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "direct");
        return new CustomExchange(DELAYED_EXCHANGE, "x-delayed-message", true, false, args);
    }

    @Bean
    public Binding rollbackBinding(Queue rollbackQueue, CustomExchange delayedExchange) {
        return BindingBuilder.bind(rollbackQueue).to(delayedExchange).with("rollback").noargs();
    }

    @Bean
    public Binding cancelBinding(Queue cancelQueue, CustomExchange delayedExchange) {
        return BindingBuilder.bind(cancelQueue).to(delayedExchange).with("cancel").noargs();
    }
}
