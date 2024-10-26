package com.practice09group04.backend.shop.restful.service;


import com.practice09group04.backend.shared.InvoiceOperationMessageDto;
import com.practice09group04.backend.shared.InvoiceUpdatedDto;
import com.practice09group04.backend.shared.JsonParser;
import com.practice09group04.backend.shared.RabbitMqConfiguration;
import com.practice09group04.backend.shared.dto.CollectionPoint;
import com.practice09group04.backend.shared.dto.DeliveryRequest;
import com.practice09group04.backend.shared.dto.Parcel;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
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
                break;


            case "updated":

                if (invoiceUpdatedDto.getStatus() == INVOICE_STATUS.PAID) {
                    order.setOrderStatus(OrderStatus.PAID);

                    //Notify the delivery system
                    DeliveryRequest deliveryRequest = prepareDeliveryRequest(order);
                    rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_REQUEST_QUEUE, deliveryRequest);
                }

                break;
            case "create-error":
                logger.warn("Rollback the order due to the creation error of the invoice...");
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
                break;
        }

        purchaseOrderRepository.save(order);


    }

    @RabbitListener(queues = RabbitMqConfiguration.DELIVERY_STATUS_QUEUE)
    public void receiveDeliveryStatus(String message) {
        System.out.println("Delivery Message: " + message);
    }

    @RabbitListener(queues = RabbitMqConfiguration.DELIVERY_LOST_QUEUE)
    public void receiveDeliveryLost(DeliveryRequest deliveryRequest) {
        // TODO: handle delivery lost
    }

    public HashMap<CollectionPoint, List<Parcel>> getCollectionPointListHashMap(Collection<OrderAllocation> orderAllocations) {
        HashMap<CollectionPoint, List<Parcel>> parcelMaps = new HashMap<>();
        for (OrderAllocation orderAllocation : orderAllocations) {

            // Extract warehouse information and map into Collection Point DTO
            CollectionPoint collectionPoint = new CollectionPoint();
            collectionPoint.setId(orderAllocation.getWarehouse().getId());
            collectionPoint.setName(orderAllocation.getWarehouse().getWarehouseName());
            collectionPoint.setAddress(orderAllocation.getWarehouse().getAddress());

            // Extract product and its quantity to Parcel DTO and link to its warehouse
            Parcel parcel = new Parcel();
            parcel.setParcelId(orderAllocation.getProduct().getId());
            parcel.setQuantity(orderAllocation.getQuantity());
            if(parcelMaps.containsKey(collectionPoint)) {
                List<Parcel> parcelList = parcelMaps.get(collectionPoint);
                parcelList.add(parcel);
            } else {
                List<Parcel> parcelList = new ArrayList<>();
                parcelList.add(parcel);
                parcelMaps.put(collectionPoint, parcelList);
            }
        }
        return parcelMaps;
    }

    public DeliveryRequest prepareDeliveryRequest(PurchaseOrder order) {
        DeliveryRequest deliveryRequest = new DeliveryRequest();
        deliveryRequest.setOrderId(order.getId());
        deliveryRequest.setCustomerName(order.getUser().getUsername());

        //TODO: add user email field to purchase order
        deliveryRequest.setCustomerEmail("");

        // Retrieve all order allocations by the purchase order ID
        Collection<OrderAllocation> orderAllocations = orderAllocationRepository.findByPurchaseOrder(order);
        HashMap<CollectionPoint, List<Parcel>> parcelMaps = getCollectionPointListHashMap(orderAllocations);

        // Prepare DeliveryRequest DTO using the above Collection Point DTO and Parcel DTO
        List<CollectionPoint> collectionPoints = new ArrayList<>();
        for (Map.Entry<CollectionPoint, List<Parcel>> entry : parcelMaps.entrySet()) {
            CollectionPoint collectionPoint = entry.getKey();
            List<Parcel> parcels = entry.getValue();
            collectionPoint.setParcels(parcels);
            collectionPoints.add(collectionPoint);
        }
        deliveryRequest.setCollectionPoints(collectionPoints);
        return deliveryRequest;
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
