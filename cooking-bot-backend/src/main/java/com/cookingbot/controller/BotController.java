package com.cookingbot.controller;

import com.cookingbot.model.Bot;
import com.cookingbot.service.BotService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bots")
@CrossOrigin(origins = "*")
public class BotController {

    private final BotService botService;

    public BotController(BotService botService) {
        this.botService = botService;
    }

    @PostMapping
    public ResponseEntity<Bot> addBot() {
        return ResponseEntity.status(HttpStatus.CREATED).body(botService.addBot());
    }

    @DeleteMapping
    public ResponseEntity<?> removeNewestBot() {
        boolean removed = botService.removeNewestBot();
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No active bots to remove."));
        }
        return ResponseEntity.ok(Map.of("message", "Newest bot successfully removed."));
    }
}
