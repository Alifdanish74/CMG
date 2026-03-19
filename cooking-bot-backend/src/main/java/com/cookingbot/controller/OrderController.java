package com.cookingbot.controller;

import com.cookingbot.model.Order;
import com.cookingbot.service.OrderQueueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderQueueService orderQueueService;

    public OrderController(OrderQueueService orderQueueService) {
        this.orderQueueService = orderQueueService;
    }

    @PostMapping("/normal")
    public ResponseEntity<Order> createNormalOrder() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderQueueService.createNormalOrder());
    }

    @PostMapping("/vip")
    public ResponseEntity<Order> createVipOrder() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderQueueService.createVipOrder());
    }
}
