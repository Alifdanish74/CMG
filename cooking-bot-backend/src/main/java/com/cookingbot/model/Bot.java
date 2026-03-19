package com.cookingbot.model;

/**
 * Immutable snapshot of a BotWorker's state at the time of the API request.
 * Used for JSON serialization only — not a live view.
 */
public class Bot {

    private final int id;
    private final BotStatus status;
    private final Integer currentOrderId;

    public Bot(int id, BotStatus status, Integer currentOrderId) {
        this.id = id;
        this.status = status;
        this.currentOrderId = currentOrderId;
    }

    public int getId() { return id; }
    public BotStatus getStatus() { return status; }
    public Integer getCurrentOrderId() { return currentOrderId; }
}
