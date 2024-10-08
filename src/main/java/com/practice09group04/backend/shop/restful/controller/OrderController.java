package com.practice09group04.backend.shop.restful.controller;

import com.practice09group04.backend.shop.restful.dto.OrderDTO;
import com.practice09group04.backend.shop.restful.entity.User;
import com.practice09group04.backend.shop.restful.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/product={productId}&quantity={quantity}")
    public ResponseEntity<OrderDTO> createOrder(@PathVariable Long productId, @PathVariable int quantity) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        OrderDTO orderDTO = orderService.newOrder(user.getId(), productId, quantity);
        return ResponseEntity.ok(orderDTO);
    }

    @PutMapping("/order={orderId}")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long orderId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        OrderDTO orderDTO = orderService.rollbackOrder(user.getId(), orderId);
        return ResponseEntity.ok(orderDTO);
    }

}
