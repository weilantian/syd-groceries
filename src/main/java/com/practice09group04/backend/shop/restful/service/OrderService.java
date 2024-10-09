package com.practice09group04.backend.shop.restful.service;

import com.practice09group04.backend.bank.service.InvoiceService;
import com.practice09group04.backend.shared.CreateInvoiceMessageDto;
import com.practice09group04.backend.shared.InvoiceCreateResponseDto;
import com.practice09group04.backend.shared.JsonParser;
import com.practice09group04.backend.shop.restful.RabbitMqConfiguration;
import com.practice09group04.backend.shop.restful.dto.OrderDTO;
import com.practice09group04.backend.shop.restful.entity.*;
import com.practice09group04.backend.shop.restful.error.InsufficientInventoryException;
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
import java.util.Map;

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
    public OrderDTO newOrder(Long userId, Long productId, int quantity) throws InsufficientInventoryException {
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

        CreateInvoiceMessageDto createInvoiceMessageDto = CreateInvoiceMessageDto
                .builder()
                .memo("Shop System Order #"+purchaseOrder.getId().toString()+" ordered by User " + purchaseOrder.getUser().getUsername())
                .amount(purchaseOrder.getTotalPrice())
                .toAccountId(0)
                .orderId(purchaseOrder.getId())
                .build();



        return new OrderDTO(purchaseOrder);
    }

    @RabbitListener(queues = RabbitMqConfiguration.CREATE_INVOICE_RESPONSE_QUEUE)
    public void receivedBankInvoice(Message message) {
        InvoiceCreateResponseDto invoiceCreateResponseDto = JsonParser.mapToObject(
                new String(message.getBody()),
                InvoiceCreateResponseDto.class
        );

        if (!invoiceCreateResponseDto.isSuccess()) {
            return;
            //TODO: Failed, require a rollback
        }

        //Find the order

        PurchaseOrder order = purchaseOrderRepository
                .findById(invoiceCreateResponseDto.getOrderId())
                .orElseThrow();

        order.setInvoiceId(invoiceCreateResponseDto.getInvoiceId());

        purchaseOrderRepository.save(order);

        logger.info("Invoice received by store, updated invoiceId of orderId"
                +order.getId() + "to " + order.getInvoiceId());


    }

    @Transactional
    @RabbitListener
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
