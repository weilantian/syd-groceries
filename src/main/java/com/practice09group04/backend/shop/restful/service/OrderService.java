package com.practice09group04.backend.shop.restful.service;

import com.practice09group04.backend.bank.model.INVOICE_STATUS;
import com.practice09group04.backend.shared.InvoiceOperationMessageDto;
import com.practice09group04.backend.shared.InvoiceUpdatedDto;
import com.practice09group04.backend.shared.JsonParser;
import com.practice09group04.backend.shared.RabbitMqConfiguration;
import com.practice09group04.backend.shop.restful.dto.OrderDTO;
import com.practice09group04.backend.shop.restful.entity.*;
import com.practice09group04.backend.shop.restful.error.InsufficientInventoryException;
import com.practice09group04.backend.shop.restful.error.InvalidQuantityException;
import com.practice09group04.backend.shop.restful.error.RollbackFailedException;
import com.practice09group04.backend.shop.restful.repository.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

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

        return new OrderDTO(purchaseOrder);
    }

    @RabbitListener(queues = RabbitMqConfiguration.INVOICE_UPDATED_QUEUE)
    public void receivedBankInvoice(Message message) {



                InvoiceUpdatedDto invoiceUpdatedDto = JsonParser.mapToObject(
                new String(message.getBody()),
                InvoiceUpdatedDto.class
        );

        PurchaseOrder order = purchaseOrderRepository
                .findById(invoiceUpdatedDto.getOrderId())
                .orElseThrow();

        switch (invoiceUpdatedDto.getType()) {
            case "created":
                order.setInvoiceId(invoiceUpdatedDto.getId());


            case "updated":

                if (invoiceUpdatedDto.getStatus() == INVOICE_STATUS.PAID) {
                    order.setOrderStatus(OrderStatus.PAID);
                    //TODO: Notify the delivery system
                }

                break;
            case "create-error":
                //TODO: Add logic to rollback,
                break;
        }


//        if (!invoiceCreateResponseDto.isSuccess()) {
//            return;
//            //TODO: Failed, require a rollback
//        }

        //Find the order

        purchaseOrderRepository.save(order);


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
}
