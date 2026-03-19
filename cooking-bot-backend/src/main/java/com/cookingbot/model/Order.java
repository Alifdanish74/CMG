package com.cookingbot.model;

public class Order {

    private final int id;
    private final OrderType type;
    private volatile OrderStatus status;

    public Order(int id, OrderType type) {
        this.id = id;
        this.type = type;
        this.status = OrderStatus.PENDING;
    }

    public int getId() { return id; }
    public OrderType getType() { return type; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
}
