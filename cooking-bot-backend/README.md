# Cooking Bot Backend

An in-memory, concurrent order processing simulator built with **Java 17** and **Spring Boot 3.x**. Zero databases, zero JPA — all state lives in thread-safe in-memory structures.

---

## Prerequisites
- Java 17+
- Maven 3.6+

---

## How to Run

```bash
# Navigate into the project
cd cooking-bot-backend

# Run all tests
mvn test

# Start the application (default port 8080)
mvn spring-boot:run
```

---

## API Reference

### Orders
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/orders/normal` | Create a Normal order → placed at end of PENDING queue |
| `POST` | `/api/orders/vip` | Create a VIP order → placed before all Normal orders in PENDING queue |

### Bots
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/bots` | Add a Cooking Bot; it immediately starts polling the queue |
| `DELETE` | `/api/bots` | Remove and interrupt the **newest** bot |

### State
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/state` | Full snapshot — pending, completed, and bot statuses |

#### Sample `GET /api/state` Response
```json
{
  "pendingOrders": [
    { "id": 3, "type": "VIP",    "status": "PENDING" },
    { "id": 1, "type": "NORMAL", "status": "PENDING" }
  ],
  "completedOrders": [
    { "id": 2, "type": "NORMAL", "status": "COMPLETE" }
  ],
  "bots": [
    { "id": 1, "status": "PROCESSING", "currentOrderId": 3 },
    { "id": 2, "status": "IDLE",       "currentOrderId": null }
  ]
}
```

---

## Design Decisions

### 1. Priority Queue
`PriorityBlockingQueue<Order>` with a two-level comparator:
1. **Type weight** — VIP maps to `0`, NORMAL to `1` → VIP always wins
2. **Order ID** — lower ID (earlier creation) is served first within the same type

This satisfies: *VIP before Normal; FIFO within each tier; globally unique, strictly increasing IDs via `AtomicInteger`.*

### 2. Bot Thread Model — Platform Daemon Threads (Java 17)
Each bot runs on a **daemon platform thread** (`Thread.setDaemon(true)`). Daemon threads allow the JVM to exit cleanly when no user threads remain, so running bots don't block application shutdown.

> **Why not virtual threads?** `Thread.ofVirtual()` was a preview API in Java 17 requiring `--enable-preview`. Platform threads are stable, simpler to reason about, and more than sufficient for the small concurrency scale of this simulator.

### 3. Bot Destruction & Order Rollback Pattern

```
BotWorker.run():

  pendingRollback = null

  while (not interrupted):
      pendingRollback = null            ← reset at start of each loop
      order = queue.poll(1s)            ← interruptible; if interrupted → catch below
      if null → continue (IDLE)
      pendingRollback = order           ← set BEFORE touching order state
      order.status = PROCESSING
      Thread.sleep(10_000)              ← if interrupted here → catch below
      order.status = COMPLETE
      addCompleted(order)
      pendingRollback = null            ← clear on success

      catch InterruptedException:
          Thread.currentThread().interrupt()  ← re-set flag; while exits on next check

  Post-loop cleanup:
      if pendingRollback != null:
          order.status = PENDING
          queue.addPending(order)       ← restores with original priority
```

**Why `pendingRollback` and not just `currentOrderId`?** We need the actual `Order` object reference to call `setStatus` and re-enqueue it. `currentOrderId` (an `Integer`) is only used for the JSON snapshot visible to the frontend.

### 4. Thread Safety Summary

| Component | Mechanism | Rationale |
|-----------|-----------|-----------|
| Pending queue | `PriorityBlockingQueue` | Thread-safe priority poll + offer |
| Completed list | `CopyOnWriteArrayList` | High read frequency, low write frequency |
| Bot list | `ArrayList` + `synchronized` methods on `BotService` | Prevents add/remove race on list size/index |
| Order ID counter | `AtomicInteger` | Lock-free, strictly monotone |
| Bot ID counter | `AtomicInteger` | Same |
| `Order.status` | `volatile` field | Visibility across threads without locking |
| `BotWorker.status`, `.currentOrderId` | `volatile` fields | Safe reads by `StateController` polling thread |

### 5. No Persistence
All state is in-memory. Restarting the application resets all orders and bots. This is intentional per the requirements.

---

## Running Tests

```bash
mvn test
```

**`OrderQueueServiceTest`** (8 pure unit tests — no threads):
- VIP jumps queue over Normal
- Multiple VIPs served FIFO
- Normal orders served FIFO
- Re-queued VIP still takes priority over existing Normal orders
- `getPendingOrdersSorted()` returns correct order
- Order IDs are unique and strictly increasing
- Completed orders tracked separately from pending

**`BotServiceTest`** (8 integration tests — real threads with controlled delays):
- Adding bots registers them correctly
- Removing from empty list returns `false`
- Bot becomes IDLE when queue is empty
- Bot picks up order and becomes PROCESSING
- Destroying a bot mid-processing returns the order to PENDING queue ✓
- `DELETE /api/bots` removes the *last added* bot, preserving older bots
