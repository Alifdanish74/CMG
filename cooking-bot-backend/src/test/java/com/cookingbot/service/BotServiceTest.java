package com.cookingbot.service;

import com.cookingbot.model.Bot;
import com.cookingbot.model.BotStatus;
import com.cookingbot.model.Order;
import com.cookingbot.model.OrderStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class BotServiceTest {

    private OrderQueueService orderQueueService;
    private BotService botService;

    @BeforeEach
    void setUp() {
        orderQueueService = new OrderQueueService();
        botService = new BotService(orderQueueService);
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        // Remove all bots to stop daemon threads after each test
        List<Bot> bots = botService.getAllBots();
        for (int i = 0; i < bots.size(); i++) {
            botService.removeNewestBot();
        }
        Thread.sleep(300); // allow threads to terminate cleanly
    }

    @Test
    void addBotCreatesAndRegistersOneBot() {
        botService.addBot();
        assertThat(botService.getAllBots()).hasSize(1);
    }

    @Test
    void addMultipleBotsAreAllTracked() {
        botService.addBot();
        botService.addBot();
        botService.addBot();
        assertThat(botService.getAllBots()).hasSize(3);
    }

    @Test
    void removeNewestBotReturnsFalseWhenNoBots() {
        assertThat(botService.removeNewestBot()).isFalse();
    }

    @Test
    void removeNewestBotDecreasesBotCount() throws InterruptedException {
        botService.addBot();
        botService.addBot();
        Thread.sleep(200);

        boolean removed = botService.removeNewestBot();
        assertThat(removed).isTrue();
        Thread.sleep(300); // let interrupt propagate
        assertThat(botService.getAllBots()).hasSize(1);
    }

    @Test
    void botBecomesIdleWhenQueueIsEmpty() throws InterruptedException {
        botService.addBot();
        Thread.sleep(1_300); // longer than 1s poll timeout — bot must have cycled to IDLE

        assertThat(botService.getAllBots().get(0).getStatus()).isEqualTo(BotStatus.IDLE);
    }

    @Test
    void botBecomesProcessingAfterPickingUpOrder() throws InterruptedException {
        orderQueueService.createNormalOrder();
        botService.addBot();
        Thread.sleep(600); // allow bot to dequeue and enter PROCESSING state

        Bot bot = botService.getAllBots().get(0);
        assertThat(bot.getStatus()).isEqualTo(BotStatus.PROCESSING);
        assertThat(bot.getCurrentOrderId()).isNotNull();
    }

    @Test
    void destroyingBotDuringProcessingReturnsOrderToPendingQueue() throws InterruptedException {
        orderQueueService.createNormalOrder(); // id=1
        botService.addBot();
        Thread.sleep(800); // wait for bot to pick up order

        assertThat(botService.getAllBots().get(0).getStatus()).isEqualTo(BotStatus.PROCESSING);

        botService.removeNewestBot();          // interrupt during 10-second sleep
        Thread.sleep(600);                     // allow BotWorker post-loop cleanup to run

        assertThat(botService.getAllBots()).isEmpty();

        // Order must be back in the PENDING queue with correct status
        Order returned = orderQueueService.pollPending(1, TimeUnit.SECONDS);
        assertThat(returned).isNotNull();
        assertThat(returned.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void removeNewestBotRemovesLastAddedNotFirst() throws InterruptedException {
        Bot bot1 = botService.addBot();
        Thread.sleep(100);
        botService.addBot(); // bot2 is newest

        botService.removeNewestBot();
        Thread.sleep(300);

        List<Bot> remaining = botService.getAllBots();
        assertThat(remaining).hasSize(1);
        assertThat(remaining.get(0).getId()).isEqualTo(bot1.getId());
    }
}
