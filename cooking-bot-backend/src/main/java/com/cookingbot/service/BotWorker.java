package com.cookingbot.service;

import com.cookingbot.model.BotStatus;
import com.cookingbot.model.Order;
import com.cookingbot.model.OrderStatus;

import java.util.concurrent.TimeUnit;

/**
 * Runnable that represents one Cooking Bot.
 *
 * <p><b>Rollback invariant:</b> {@code pendingRollback} is set immediately after
 * an order is dequeued and cleared only on successful completion. If the thread
 * is interrupted during the 10-second sleep, the post-loop cleanup code detects
 * a non-null {@code pendingRollback} and re-queues the order with original priority.
 */
public class BotWorker implements Runnable {

    private final int id;
    private final OrderQueueService queueService;

    private volatile BotStatus status = BotStatus.IDLE;
    private volatile Integer currentOrderId = null;

    BotWorker(int id, OrderQueueService queueService) {
        this.id = id;
        this.queueService = queueService;
    }

    @Override
    public void run() {
        Order pendingRollback = null;

        while (!Thread.currentThread().isInterrupted()) {
            try {
                // Reset state at start of each iteration
                status = BotStatus.IDLE;
                currentOrderId = null;
                pendingRollback = null;

                Order order = queueService.pollPending(1, TimeUnit.SECONDS);
                if (order == null) continue; // queue empty — stay IDLE, loop again

                // Track the order BEFORE mutating state so rollback is always possible
                pendingRollback = order;
                currentOrderId = order.getId();
                order.setStatus(OrderStatus.PROCESSING);
                status = BotStatus.PROCESSING;

                Thread.sleep(10_000); // simulate 10-second cook time

                // --- Successful completion ---
                order.setStatus(OrderStatus.COMPLETE);
                queueService.addCompleted(order);
                pendingRollback = null; // clear — no rollback needed
                currentOrderId = null;

            } catch (InterruptedException e) {
                // Re-set interrupt flag so the while-condition sees it and exits
                Thread.currentThread().interrupt();
            }
        }

        // Post-loop cleanup: restore in-progress order to the pending queue
        if (pendingRollback != null) {
            pendingRollback.setStatus(OrderStatus.PENDING);
            queueService.addPending(pendingRollback);
        }
    }

    public int getId() { return id; }
    public BotStatus getStatus() { return status; }
    public Integer getCurrentOrderId() { return currentOrderId; }
}
