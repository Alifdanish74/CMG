package com.cookingbot.controller;

import com.cookingbot.model.Bot;
import com.cookingbot.model.Order;
import com.cookingbot.service.BotService;
import com.cookingbot.service.OrderQueueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StateController {

    private final OrderQueueService orderQueueService;
    private final BotService botService;

    public StateController(OrderQueueService orderQueueService, BotService botService) {
        this.orderQueueService = orderQueueService;
        this.botService = botService;
    }

    /**
     * Returns a complete snapshot of all application state for the frontend to render.
     * Pending orders are returned in priority order (VIP first, then by id).
     */
    @GetMapping("/state")
    public ResponseEntity<Map<String, Object>> getState() {
        List<Order> pending = orderQueueService.getPendingOrdersSorted();
        List<Order> completed = orderQueueService.getCompletedOrders();
        List<Bot> bots = botService.getAllBots();

        return ResponseEntity.ok(Map.of(
                "pendingOrders", pending,
                "completedOrders", completed,
                "bots", bots
        ));
    }
}
