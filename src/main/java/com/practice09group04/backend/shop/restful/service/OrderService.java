package com.practice09group04.backend.shop.restful.service;

import com.practice09group04.backend.shop.restful.dto.OrderDTO;
import com.practice09group04.backend.shop.restful.entity.*;
import com.practice09group04.backend.shop.restful.error.InsufficientInventoryException;
import com.practice09group04.backend.shop.restful.error.RollbackFailedException;
import com.practice09group04.backend.shop.restful.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class OrderService {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderAllocationRepository orderAllocationRepository;

    public OrderService(UserRepository userRepository, ProductRepository productRepository,
                        PurchaseOrderRepository purchaseOrderRepository,
                        InventoryRepository inventoryRepository,
                        OrderAllocationRepository orderAllocationRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.inventoryRepository = inventoryRepository;
        this.orderAllocationRepository = orderAllocationRepository;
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

        return new OrderDTO(purchaseOrder);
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
