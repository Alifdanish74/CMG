package com.cookingbot.service;

import com.cookingbot.model.Bot;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class BotService {

    private final OrderQueueService orderQueueService;
    private final AtomicInteger botIdCounter = new AtomicInteger(0);

    // Plain ArrayList guarded by synchronized methods to prevent add/remove races
    private final List<BotEntry> activeBots = new ArrayList<>();

    public BotService(OrderQueueService orderQueueService) {
        this.orderQueueService = orderQueueService;
    }

    /** Creates a new bot, starts it on a daemon thread, and registers it. */
    public synchronized Bot addBot() {
        int botId = botIdCounter.incrementAndGet();
        BotWorker worker = new BotWorker(botId, orderQueueService);

        Thread thread = new Thread(worker, "cooking-bot-" + botId);
        thread.setDaemon(true); // allow JVM shutdown even if bots are running
        thread.start();

        activeBots.add(new BotEntry(worker, thread));
        return toBot(worker);
    }

    /**
     * Interrupts and removes the newest (last-added) bot.
     * If it was mid-processing, BotWorker's post-loop cleanup returns the order to the queue.
     *
     * @return {@code true} if a bot was removed, {@code false} if no bots exist.
     */
    public synchronized boolean removeNewestBot() {
        if (activeBots.isEmpty()) return false;
        BotEntry entry = activeBots.remove(activeBots.size() - 1);
        entry.thread().interrupt();
        return true;
    }

    public synchronized List<Bot> getAllBots() {
        List<Bot> snapshot = new ArrayList<>(activeBots.size());
        for (BotEntry entry : activeBots) {
            snapshot.add(toBot(entry.worker()));
        }
        return snapshot;
    }

    private Bot toBot(BotWorker worker) {
        return new Bot(worker.getId(), worker.getStatus(), worker.getCurrentOrderId());
    }

    private record BotEntry(BotWorker worker, Thread thread) {}
}
