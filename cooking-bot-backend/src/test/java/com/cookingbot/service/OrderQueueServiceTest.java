package com.cookingbot.service;

import com.cookingbot.model.Order;
import com.cookingbot.model.OrderStatus;
import com.cookingbot.model.OrderType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class OrderQueueServiceTest {

    private OrderQueueService service;

    @BeforeEach
    void setUp() {
        service = new OrderQueueService();
    }

    @Test
    void vipOrderTakesPriorityOverNormalOrder() throws InterruptedException {
        service.createNormalOrder(); // id=1, NORMAL
        service.createVipOrder();   // id=2, VIP

        Order first = service.pollPending(1, TimeUnit.SECONDS);
        assertThat(first).isNotNull();
        assertThat(first.getType()).isEqualTo(OrderType.VIP);
        assertThat(first.getId()).isEqualTo(2);
    }

    @Test
    void multipleVipOrdersAreServedFifoByCreationId() throws InterruptedException {
        service.createVipOrder(); // id=1
        service.createVipOrder(); // id=2
        service.createVipOrder(); // id=3

        assertThat(service.pollPending(1, TimeUnit.SECONDS).getId()).isEqualTo(1);
        assertThat(service.pollPending(1, TimeUnit.SECONDS).getId()).isEqualTo(2);
        assertThat(service.pollPending(1, TimeUnit.SECONDS).getId()).isEqualTo(3);
    }

    @Test
    void normalOrdersAreServedFifoByCreationId() throws InterruptedException {
        service.createNormalOrder(); // id=1
        service.createNormalOrder(); // id=2

        assertThat(service.pollPending(1, TimeUnit.SECONDS).getId()).isEqualTo(1);
        assertThat(service.pollPending(1, TimeUnit.SECONDS).getId()).isEqualTo(2);
    }

    @Test
    void vipAddedAfterNormalAlwaysGetsServedFirst() throws InterruptedException {
        service.createNormalOrder(); // id=1
        service.createNormalOrder(); // id=2
        service.createVipOrder();    // id=3, VIP — should jump the queue

        Order first = service.pollPending(1, TimeUnit.SECONDS);
        assertThat(first.getType()).isEqualTo(OrderType.VIP);
        assertThat(first.getId()).isEqualTo(3);
    }

    @Test
    void requeuingVipOrderRestoresItsPriorityOverNormal() throws InterruptedException {
        service.createNormalOrder(); // id=1, NORMAL
        service.createVipOrder();    // id=2, VIP

        // Simulate bot picking up VIP, then being interrupted during processing
        Order polled = service.pollPending(1, TimeUnit.SECONDS); // VIP dequeued
        polled.setStatus(OrderStatus.PENDING);
        service.addPending(polled); // re-enqueue

        // Queue now has: NORMAL(1) + re-queued VIP(2)
        Order next = service.pollPending(1, TimeUnit.SECONDS);
        assertThat(next.getType()).isEqualTo(OrderType.VIP);
        assertThat(next.getId()).isEqualTo(2);
    }

    @Test
    void getPendingOrdersSortedReturnsVipBeforeNormal() {
        service.createNormalOrder(); // id=1
        service.createVipOrder();    // id=2
        service.createNormalOrder(); // id=3

        List<Order> sorted = service.getPendingOrdersSorted();
        assertThat(sorted.get(0).getType()).isEqualTo(OrderType.VIP);
        assertThat(sorted.get(0).getId()).isEqualTo(2);
    }

    @Test
    void orderIdsAreGloballyUniqueAndStrictlyIncreasing() {
        Order o1 = service.createNormalOrder();
        Order o2 = service.createVipOrder();
        Order o3 = service.createNormalOrder();

        assertThat(o1.getId()).isLessThan(o2.getId());
        assertThat(o2.getId()).isLessThan(o3.getId());
    }

    @Test
    void completedOrdersAreTrackedSeparately() {
        Order order = service.createNormalOrder();
        order.setStatus(OrderStatus.COMPLETE);
        service.addCompleted(order);

        assertThat(service.getCompletedOrders()).hasSize(1);
        assertThat(service.getCompletedOrders().get(0).getStatus()).isEqualTo(OrderStatus.COMPLETE);
        // Completed orders do NOT appear in pending
        assertThat(service.getPendingOrdersSorted()).isEmpty();
    }
}
