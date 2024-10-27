package com.practice09group04.backend.shop.restful.controller;

import com.practice09group04.backend.shop.restful.dto.OrderDTO;
import com.practice09group04.backend.shop.restful.entity.User;
import com.practice09group04.backend.shop.restful.error.CancelOrderAfterPaymentException;
import com.practice09group04.backend.shop.restful.service.OrderService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping()
    public ResponseEntity<OrderDTO> createOrder(@RequestBody CreateOrderBody createOrderBody) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        OrderDTO orderDTO = orderService.newOrder(user.getId(), createOrderBody.getProductId(), createOrderBody.getQuantity());
        return ResponseEntity.ok(orderDTO);
    }

    @GetMapping()
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        List<OrderDTO> orderDTOs = orderService.getAllOrders(user.getId());
        return ResponseEntity.ok(orderDTOs);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long orderId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        OrderDTO orderDTO = orderService.getOrder(user.getId(), orderId);
        return ResponseEntity.ok(orderDTO);
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long orderId) throws CancelOrderAfterPaymentException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        OrderDTO orderDTO = orderService.cancelOrderBeforePayment(user, orderId);
        return ResponseEntity.ok(orderDTO);
    }

    @Getter
    static
    class CreateOrderBody {
        private long productId;
        private int quantity;
    }

}
