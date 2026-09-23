# Order Processing System — System Design (Week 6)

> **Documentation only.** The Week 6 article reasons through this design in depth but, like Week 4, does not mention building a runnable implementation — no "Implementation Notes" / tech-stack section. This folder is a design doc only, no code project.

## 1. Problem Statement

Design an order-processing system that uses asynchronous messaging so that slow or unavailable downstream steps (payment, inventory, email) don't block the user-facing response — while explicitly designing for the new failure modes that asynchronous processing introduces: duplicate messages, partial failures, retries, and ordering.

## 2. Requirements

### Functional
- Accept an order creation request from the user (synchronous)
- Persist the order and publish an `OrderCreated` event
- Process payment, inventory, and email asynchronously after the order is accepted

### Non-Functional
- Low user-facing latency (don't make the user wait on work that doesn't need to happen before responding)
- Resilience to traffic spikes (the queue absorbs bursts instead of forcing every downstream service to handle them immediately)
- Loose coupling between the order service and downstream services
- Safe handling of duplicate/redelivered messages (idempotency)

> These aren't given as an explicit bulleted FR/NFR list in the article (unlike Weeks 1-4) — they're derived directly from the reasons the article gives for going asynchronous and from the order-processing exercise itself, not invented beyond that.

## 3. Scale Assumptions

> **[Illustrative example from the article, not a firm scale assumption]** The article uses a hypothetical example to motivate why queues help absorb spikes: a system normally receiving **~100 orders/minute** that suddenly receives **~10,000 orders/minute**, with the queue buffering the burst so workers can process it at a manageable speed. This is presented as an illustration of the concept, not a stated scale assumption for a real system — no other traffic numbers are given.

## 4. High-Level Architecture

```
User
 ↓
POST /orders
 ↓
Order Service
 ↓
Order DB
 ↓
OrderCreated (event)
 ↓
Queue
 ↓
Order Worker
 /    |    \
Payment Inventory Email
```

### Synchronous vs Asynchronous Boundary
- **Synchronous:** create order → save order → publish `OrderCreated` message → return response to user
- **Asynchronous:** the Order Worker consumes the queued message and drives payment, inventory, and email processing

The article notes the boundary isn't fixed: "if the user needs an immediate payment result, payment might need to remain synchronous. If the result can be processed later, it may be a good candidate for asynchronous processing." The guiding question is: *which operations actually need to happen before the user receives a response?*

### Queue vs Pub/Sub (concept, as applied here)
The article distinguishes two messaging patterns: a **queue**, where multiple workers share a pool of work ("someone needs to do this work"), and **pub/sub**, where an event is broadcast to independent interested consumers ("something happened; whoever cares can react"). The order-processing diagram above uses the queue + worker pattern; the article separately illustrates how the same `OrderCreated` event could instead be published to a broker for independent consumers (email, analytics, inventory, fraud) to react to — a variation on the same design, not the specific architecture chosen for this exercise.

## 5. Data Model

No database schema is given for the order table itself. What the article does define is the **event/message schema** used to communicate between the Order Service and its workers:

```json
{
  "type": "OrderCreated",
  "orderId": "12345"
}
```

```json
{
  "type": "PaymentRequested",
  "orderId": "12345"
}
```

With a unique event ID added for de-duplication:

```json
{
  "eventId": "abc-123",
  "type": "PaymentRequested",
  "orderId": "order-456"
}
```

> **[PLACEHOLDER]** No column-level schema for the `Order DB` itself is given in the article.

## 6. Key Design Decisions

**Delivery guarantee: at-least-once + idempotent consumers**
→ True exactly-once delivery is difficult to guarantee across distributed components (e.g. a payment could succeed but the consumer crash before recording it, so a retry can't tell whether the original attempt succeeded). Rather than assuming duplicates will never happen, the article's stated approach is to accept at-least-once delivery and make consumers idempotent, so duplicates are safe instead of dangerous.

**Idempotency via event IDs**
→ Every event carries a unique `eventId`. The consumer tracks processed event IDs; if it sees an ID it's already handled, it recognizes the duplicate and skips reprocessing instead of, e.g., double-charging a customer.

**Retries with backoff and jitter**
→ Not every failure is permanent — a downstream service might be briefly unavailable. Instead of retrying immediately and indefinitely, the article uses a limited number of attempts with increasing backoff (example: 1s → 2s → 4s → 8s), reducing the risk of overloading an already-struggling service.

**Dead Letter Queue (DLQ) after repeated failures**
→ Rather than retrying forever, a message that keeps failing (invalid data, persistent downstream failure, a bug, an unexpected edge case) is moved to a DLQ after a bounded number of attempts, so engineers can inspect it without it interfering with normal processing.

**Ordering treated as a business requirement, not a default**
→ Some event pairs matter in order (`OrderCreated` before `OrderCancelled`); others don't (repeated `ProductViewed` events). The article's position: don't enable strict ordering everywhere by default — it's a trade-off, since stronger ordering guarantees restrict how much work can be processed in parallel.

## 7. Bottlenecks & Failure Handling

- **Worker crashes after doing the work but before acknowledging the message** (e.g. after charging the customer) → the system can't tell whether the message was fully processed, which is exactly why at-least-once delivery + idempotent consumers is the chosen approach: a safe retry, rather than trying to prevent the crash scenario outright.
- **Duplicate message delivery** → handled by tracking `eventId`s and skipping already-processed events.
- **Traffic spikes** → the queue buffers bursts (see the 100 → 10,000 orders/minute example) so downstream workers process at a manageable, controlled rate instead of every service being hit by the full spike directly.
- **Repeated/permanent processing failures** → bounded retries with backoff/jitter, then routed to a DLQ instead of retrying forever.
- **Out-of-order delivery** → only a problem where ordering is an actual business requirement; addressed by treating ordering as something to design for explicitly per event type, not something to assume.

## 8. Future Improvements

> **[PLACEHOLDER]** The article's own "What's Next" section covers next week's general topic (replication, consistency models, read replicas) rather than extensions to this specific order-processing design, so nothing further is listed here to avoid inventing scope the article doesn't cover.
