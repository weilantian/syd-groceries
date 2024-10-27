package com.practice09group04.backend.shop.restful.service;


import com.practice09group04.backend.shared.InvoiceOperationMessageDto;
import com.practice09group04.backend.shared.InvoiceUpdatedDto;
import com.practice09group04.backend.shared.JsonParser;
import com.practice09group04.backend.shared.RabbitMqConfiguration;

import com.practice09group04.backend.shared.dto.DeliveryRequestDto;

import com.practice09group04.backend.shared.model.DELIVERY_STATUS;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import com.practice09group04.backend.shop.restful.dto.OrderDTO;
import com.practice09group04.backend.shop.restful.entity.*;
import com.practice09group04.backend.shop.restful.error.CancelOrderAfterPaymentException;
import com.practice09group04.backend.shop.restful.error.InsufficientInventoryException;
import com.practice09group04.backend.shop.restful.error.InvalidQuantityException;
import com.practice09group04.backend.shop.restful.error.RollbackFailedException;
import com.practice09group04.backend.shop.restful.repository.*;

import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class OrderService {

    Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderAllocationRepository orderAllocationRepository;

    private final RabbitTemplate rabbitTemplate;

    public OrderService(UserRepository userRepository, ProductRepository productRepository,
                        PurchaseOrderRepository purchaseOrderRepository,
                        InventoryRepository inventoryRepository,
                        OrderAllocationRepository orderAllocationRepository,
                        RabbitTemplate rabbitTemplate) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.inventoryRepository = inventoryRepository;
        this.orderAllocationRepository = orderAllocationRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public List<OrderDTO> getAllOrders(Long userId) {
        User user = userRepository.getReferenceById(userId);
        List<PurchaseOrder> orders = purchaseOrderRepository.findByUser(user);
        List<OrderDTO> orderDTOs = new ArrayList<>();
        orders.forEach(order -> orderDTOs.add(new OrderDTO(order)));
        return orderDTOs;
    }

    @Transactional
    public OrderDTO getOrder(Long userId, Long orderId) {
        User user = userRepository.getReferenceById(userId);
        PurchaseOrder order = purchaseOrderRepository.findByIdAndUser(orderId, user).orElseThrow();
        return new OrderDTO(order);
    }

    @Transactional
    public OrderDTO newOrder(Long userId, Long productId, int quantity) throws InsufficientInventoryException,InvalidQuantityException {

        if (quantity<1) {
            throw new InvalidQuantityException();
        }

        User user = userRepository.getReferenceById(userId);
        Product product = productRepository.getReferenceById(productId);

        Collection<Inventory> inventories = inventoryRepository.findByProductIdOrderByQuantityDesc(productId);
        int remainingQuantity = quantity;
        List<Inventory> changedInventories = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();
        for (Inventory inventory : inventories) {
            if (inventory.getQuantity() < remainingQuantity) {
                quantities.add(inventory.getQuantity());
                remainingQuantity -= inventory.getQuantity();
                inventory.setQuantity(0);
                changedInventories.add(inventory);
            } else {
                quantities.add(remainingQuantity);
                inventory.setQuantity(inventory.getQuantity() - remainingQuantity);
                remainingQuantity = 0;
                changedInventories.add(inventory);
                break;
            }
        }

        if (remainingQuantity > 0) {
            throw new InsufficientInventoryException();
        }

        PurchaseOrder purchaseOrder = new PurchaseOrder(user, product, quantity, OrderStatus.PENDING);
        purchaseOrder = purchaseOrderRepository.save(purchaseOrder);
        for (int i = 0; i < quantities.size(); i++) {
            Inventory inventory = inventoryRepository.save(changedInventories.get(i));
            OrderAllocation orderAllocation = new OrderAllocation(purchaseOrder, inventory, quantities.get(i));
            orderAllocationRepository.save(orderAllocation);
        }

        //Create a payment link with the order created

        InvoiceOperationMessageDto createInvoiceMessageDto = InvoiceOperationMessageDto
                .builder()
                .memo("Shop System Order #"+purchaseOrder.getId().toString()+" ordered by User " + purchaseOrder.getUser().getUsername())
                .amount(purchaseOrder.getTotalPrice())
                .toAccountId(0)
                .orderId(purchaseOrder.getId())
                .build();

        String encoded = JsonParser.mapToJson(createInvoiceMessageDto);

       rabbitTemplate.send(RabbitMqConfiguration.INVOICE_EXCHANGE,"create",new Message(encoded.getBytes()));
        scheduleRollback(purchaseOrder.getId());

        return new OrderDTO(purchaseOrder);
    }

    @RabbitListener(queues = RabbitMqConfiguration.INVOICE_UPDATED_QUEUE)
    @Transactional
    public void receivedBankInvoice(Message message) throws InterruptedException {
                InvoiceUpdatedDto invoiceUpdatedDto = JsonParser.mapToObject(
                new String(message.getBody()),
                InvoiceUpdatedDto.class
        );

        if (invoiceUpdatedDto.getType() == null) {
            logger.error("The type is null for order id {}, invoice id {}, status {}, type {}, ",
                    invoiceUpdatedDto.getOrderId(),
                    invoiceUpdatedDto.getId(),
                    invoiceUpdatedDto.getStatus(),
                    null);
            return;
        }

        Thread.sleep(1000);

        PurchaseOrder order = purchaseOrderRepository
                .findById(invoiceUpdatedDto.getOrderId())
                .orElseThrow();



        switch (invoiceUpdatedDto.getType()) {
            case "created":
                order.setInvoiceId(invoiceUpdatedDto.getId());
                break;


            case "updated":
                logger.info("The invoice has been paid for order " + invoiceUpdatedDto.getOrderId());
                if (invoiceUpdatedDto.getStatus() == INVOICE_STATUS.PAID) {
                    order.setOrderStatus(OrderStatus.PAID);

                    //Notify the delivery system
                    DeliveryRequestDto deliveryRequestDto = new DeliveryRequestDto();
                    deliveryRequestDto.setOrderId(order.getId());
                    deliveryRequestDto.setUserEmail(order.getUser().getEmail());
                    deliveryRequestDto.setStatus(DELIVERY_STATUS.UNCONFIRMED);
                    deliveryRequestDto.setDeliveries(prepareDeliveryList(order));
//                    deliveryRequestDto.setDeliveries("");
                    String deliveryJson = JsonParser.mapToJson(deliveryRequestDto);
                    rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_EXCHANGE, "delivery-request", deliveryJson);
                }

                break;
            case "create-error":
                logger.warn("Rollback the order due to the creation error of the invoice...");
                performRollbackOrder(order);
                break;
            case "refund":
                logger.warn("Successfully refund due to the delivery lost of the invoice...");
                break;
        }

        purchaseOrderRepository.save(order);


    }

    private void performRollbackOrder(PurchaseOrder order) {
        Collection<OrderAllocation> orderAllocations = orderAllocationRepository.findByPurchaseOrder(order);
        try {
            for (OrderAllocation orderAllocation : orderAllocations) {
                Warehouse warehouse = orderAllocation.getWarehouse();
                Product product = orderAllocation.getProduct();
                Inventory inventory = inventoryRepository.findByWarehouseAndProduct(warehouse, product).orElseThrow();
                inventory.setQuantity(inventory.getQuantity() + orderAllocation.getQuantity());
                orderAllocation.setQuantity(0);
                inventoryRepository.save(inventory);
                orderAllocationRepository.save(orderAllocation);
            }
            order.setOrderStatus(OrderStatus.FAILED);
        } catch (Exception e) {
            logger.error("Failed to rollback order due to invoice creation error, reason: " + e.getMessage());
        }
    }

    @RabbitListener(queues = RabbitMqConfiguration.DELIVERY_STATUS_QUEUE)
    public void receiveDeliveryStatus(String deliveryRequestDtoJson) throws InterruptedException {
        DeliveryRequestDto deliveryRequestDto = JsonParser.mapToObject(deliveryRequestDtoJson, DeliveryRequestDto.class);
        if(deliveryRequestDto.getStatus() == DELIVERY_STATUS.CONFIRMED){
            System.out.println("=======================================================================================");
            System.out.printf("Delivery Message - order Id: %d is %s - %s", deliveryRequestDto.getOrderId(),
                    deliveryRequestDto.getStatus(), deliveryRequestDto.getDeliveries());
            //Thread.sleep(1000);
        } else {
            System.out.printf("Delivery Message - order Id: %d is %s%n", deliveryRequestDto.getOrderId(), deliveryRequestDto.getStatus());
        }

        PurchaseOrder order = purchaseOrderRepository.findById(deliveryRequestDto.getOrderId()).orElseThrow();
        DELIVERY_STATUS deliveryStatus = deliveryRequestDto.getStatus();
        switch (deliveryStatus) {
            case CONFIRMED, COLLECTED, DELIVERING, DELIVERED:
                if (deliveryStatus == DELIVERY_STATUS.CONFIRMED) {
                    order.setOrderStatus(OrderStatus.CONFIRMED);
                } else if (deliveryStatus == DELIVERY_STATUS.COLLECTED) {
                    order.setOrderStatus(OrderStatus.COLLECTED);
                } else if (deliveryStatus == DELIVERY_STATUS.DELIVERING) {
                    order.setOrderStatus(OrderStatus.DELIVERING);
                } else {
                    order.setOrderStatus(OrderStatus.COMPLETED);
                }
                break;
        }
        purchaseOrderRepository.save(order);
    }

    @RabbitListener(queues = RabbitMqConfiguration.DELIVERY_LOST_QUEUE)
    public void receiveDeliveryLost(String deliveryRequestDtoJson) {
        DeliveryRequestDto deliveryRequestDto = JsonParser.mapToObject(deliveryRequestDtoJson, DeliveryRequestDto.class);
        System.out.printf("Delivery Lost Message - order Id: %d is %s%n", deliveryRequestDto.getOrderId(), deliveryRequestDto.getStatus());
        PurchaseOrder order = purchaseOrderRepository.findById(deliveryRequestDto.getOrderId()).orElseThrow();
        DELIVERY_STATUS deliveryStatus = deliveryRequestDto.getStatus();
        if (deliveryStatus == DELIVERY_STATUS.LOST) {
            order.setOrderStatus(OrderStatus.LOST);
            sendRollbackInvoiceMessage(order.getId());
            purchaseOrderRepository.save(order);
        }
    }

    private void sendRollbackInvoiceMessage(Long orderId) {
        InvoiceOperationMessageDto cancelInvoiceMessageDto = InvoiceOperationMessageDto
                .builder()
                .orderId(orderId)
                .build();

        String encoded = JsonParser.mapToJson(cancelInvoiceMessageDto);
        rabbitTemplate.send(RabbitMqConfiguration.INVOICE_EXCHANGE, "rollback", new Message(encoded.getBytes()));
    }

    public String prepareDeliveryList(PurchaseOrder order) {
        Hibernate.initialize(order.getOrderAllocations());
        Collection<OrderAllocation> orderAllocations = order.getOrderAllocations();
        StringBuilder deliveryList = new StringBuilder();
        for(OrderAllocation orderAllocation : orderAllocations){
            String warehouseName = orderAllocation.getWarehouse().getWarehouseName();
            String warehouseAddress = orderAllocation.getWarehouse().getAddress();
            String productName = orderAllocation.getProduct().getProductName();
            String quantity = String.valueOf(orderAllocation.getQuantity());
            deliveryList.append(String.format("Pick up from %s at %s - Product name: %s Quantity: %s\n",
                    warehouseName, warehouseAddress, productName, quantity));
        }
        return deliveryList.toString();
    }

    @Transactional
    public OrderDTO cancelOrderBeforePayment(User user, Long orderId) throws CancelOrderAfterPaymentException {
        PurchaseOrder order = purchaseOrderRepository.findByIdAndUser(orderId, user).orElseThrow();
        if (order.getOrderStatus() == OrderStatus.PENDING) {
            logger.info("Handle cancelling order before payment");
            sendCancelInvoiceMessage(orderId);
            return new OrderDTO(order);
        } else {
            logger.info("Forbidden cancelling order after payment");
            throw new CancelOrderAfterPaymentException();
        }
    }

    @Transactional
    public OrderDTO rollbackOrder(Long userId, Long orderId) throws RollbackFailedException {
        try {
            User user = userRepository.getReferenceById(userId);
            PurchaseOrder order = purchaseOrderRepository.findByIdAndUser(orderId, user).orElseThrow();
            Collection<OrderAllocation> orderAllocations = orderAllocationRepository.findByPurchaseOrder(order);

            for (OrderAllocation orderAllocation : orderAllocations) {
                Inventory inventory = inventoryRepository.findByWarehouseAndProduct(orderAllocation.getWarehouse(),
                        orderAllocation.getProduct()).orElseThrow();
                inventory.setQuantity(inventory.getQuantity() + orderAllocation.getQuantity());
                orderAllocation.setQuantity(0);
                orderAllocationRepository.save(orderAllocation);
                inventoryRepository.save(inventory);
            }

            order.setOrderStatus(OrderStatus.FAILED);
            order = purchaseOrderRepository.save(order);
            return new OrderDTO(order);
        } catch (Exception e) {
            throw new RollbackFailedException();
        }
    }

    public void scheduleRollback(Long orderId) {
        // 创建一个延迟消息
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELAYED_EXCHANGE, "cancel", orderId, message -> {
            message.getMessageProperties().setHeader("x-delay", 30000); // 使用消息头设置延迟 30 秒
            return message;
        });
    }

    @RabbitListener(queues = RabbitMqConfiguration.CANCEL_QUEUE)
    @Transactional
    public void handleCancelInvoice(Long orderId) {
        PurchaseOrder order = purchaseOrderRepository.findById(orderId).orElseThrow();
        if (order.getOrderStatus() == OrderStatus.PENDING) {
            logger.info("Send invoice deletion request for order: " + orderId);
            sendCancelInvoiceMessage(orderId);
        } else {
            logger.info("Already paid and stop rollback for order : " + orderId);
        }

    }

    @RabbitListener(queues = RabbitMqConfiguration.ROLLBACK_QUEUE)
    @Transactional
    public void handleRollback(Message message) {
        InvoiceUpdatedDto invoiceUpdatedDto = JsonParser.mapToObject(
                new String(message.getBody()),
                InvoiceUpdatedDto.class
        );

        PurchaseOrder order = purchaseOrderRepository.findById(invoiceUpdatedDto.getOrderId()).orElseThrow();
        logger.info("Rollback order after canceling the invoice: " + order.getId());
        rollbackOrder(order.getUser().getId(), order.getId());
    }

    private void sendCancelInvoiceMessage(Long orderId) {
        InvoiceOperationMessageDto cancelInvoiceMessageDto = InvoiceOperationMessageDto
                .builder()
                .orderId(orderId)
                .build();

        String encoded = JsonParser.mapToJson(cancelInvoiceMessageDto);
        rabbitTemplate.send(RabbitMqConfiguration.INVOICE_EXCHANGE, "delete", new Message(encoded.getBytes()));
    }
}
