package com.cookingbot.service;

import com.cookingbot.model.Order;
import com.cookingbot.model.OrderType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class OrderQueueService {

    // VIP < NORMAL; among same type, lower id (earlier creation) wins
    static final Comparator<Order> ORDER_COMPARATOR =
            Comparator.<Order, Integer>comparing(o -> o.getType() == OrderType.VIP ? 0 : 1)
                      .thenComparingInt(Order::getId);

    private final PriorityBlockingQueue<Order> pendingQueue =
            new PriorityBlockingQueue<>(16, ORDER_COMPARATOR);

    private final CopyOnWriteArrayList<Order> completedOrders = new CopyOnWriteArrayList<>();
    private final AtomicInteger orderIdCounter = new AtomicInteger(0);

    public Order createNormalOrder() {
        Order order = new Order(orderIdCounter.incrementAndGet(), OrderType.NORMAL);
        pendingQueue.offer(order);
        return order;
    }

    public Order createVipOrder() {
        Order order = new Order(orderIdCounter.incrementAndGet(), OrderType.VIP);
        pendingQueue.offer(order);
        return order;
    }

    /** Blocking poll — interruptible. Returns null on timeout. */
    public Order pollPending(long timeout, TimeUnit unit) throws InterruptedException {
        return pendingQueue.poll(timeout, unit);
    }

    /** Re-enqueues an order (e.g. from a destroyed bot), preserving its priority. */
    public void addPending(Order order) {
        pendingQueue.offer(order);
    }

    public void addCompleted(Order order) {
        completedOrders.add(order);
    }

    /** Returns a stable, priority-sorted snapshot of the pending queue. */
    public List<Order> getPendingOrdersSorted() {
        List<Order> snapshot = new ArrayList<>(pendingQueue);
        snapshot.sort(ORDER_COMPARATOR);
        return snapshot;
    }

    public List<Order> getCompletedOrders() {
        return new ArrayList<>(completedOrders);
    }
}
