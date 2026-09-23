# Payment API — System Design (Week 4)

> **Documentation only.** The Week 4 article describes and reasons through this design in depth but does not mention building a runnable implementation (no "Implementation Notes" / tech-stack section like Weeks 1-3) — so unlike those weeks, this folder is a design doc only, no code project.

## 1. Problem Statement

Design a simplified payment processing API where correctness matters more than almost any other requirement — the system must be reliable, not just available, and must avoid duplicate charges even when requests are retried after network failures.

## 2. Requirements

### Functional
- Create payments
- Retrieve payment status
- Prevent duplicate charges
- Return payment history

### Non-Functional
- High reliability
- Strong consistency
- Low latency
- Fault tolerance
- High availability

Unlike previous systems in this series, correctness is more important than raw performance.

## 3. Scale Assumptions

> **[PLACEHOLDER]** The article does not give any traffic numbers, QPS, or read/write ratios for this system. No figure should be assumed beyond what's stated here.

## 4. High-Level Architecture

The system consists of:
- Stateless API servers
- PostgreSQL for durable storage
- Redis for idempotency-key lookups
- Load balancer
- Payment processor integration (external)

### Request Flow
1. Client submits payment request (with an `Idempotency-Key` header)
2. API validates the idempotency key
3. Payment is stored in the database
4. The external payment provider is called
5. The result is returned to the client

## 5. Data Model

> **[PLACEHOLDER]** The article does not give an explicit schema/column list for this system (unlike Weeks 1 and 2). What it does establish: payments are persisted durably in PostgreSQL, and idempotency keys are looked up via Redis to detect retried requests before a duplicate charge occurs. No specific columns or types are stated, so none are invented here.

## 6. Key Design Decisions

**Idempotency Key: client-supplied, server-enforced**
→ Creating a payment is not naturally idempotent — processing the same request twice could charge the customer twice, corrupt financial records, and lose customer trust. The client sends a unique identifier with the request (`Idempotency-Key: abc123`). If the same request is retried, the server recognizes the key, returns the original result, and prevents a duplicate charge. This is called out as the single most important concept from this week.

**Timeouts**
→ A timeout prevents a request from waiting forever. Instead of hanging indefinitely, the request fails after a predefined period — protecting resources and preventing thread exhaustion.

**Retries**
→ Retries let temporary failures (a brief network blip, a short DB outage, a service restart) recover automatically. But retries are dangerous if overused: if thousands of clients immediately retry a failing service, they can amplify the outage — a "retry storm."

**Circuit Breakers**
→ When a downstream service starts failing repeatedly, a circuit breaker stops new requests early, gives the service time to recover, and protects resources — acting like an electrical fuse so one failure doesn't spread across the system.

**Reliability vs. Availability**
→ A system can be available (it always responds) without being reliable (it does the right thing). E.g., a payment service that always responds but occasionally double-charges is available but not reliable. This reframed the design priority toward correctness over uptime alone.

## 7. Bottlenecks & Failure Handling

The article frames failure handling as a set of questions to ask about every request, rather than a specific enumerated table:

- **What happens if a request runs twice?** → Handled by the idempotency key: the server recognizes the retried key and returns the original result instead of reprocessing.
- **What happens if the downstream service (payment provider) fails or is slow?** → Timeouts stop the request from hanging indefinitely; circuit breakers stop sending new requests to a repeatedly-failing dependency.
- **What happens if the response never arrives?** → The client can safely retry, because the idempotency key makes the retry safe.
- **What happens if retries overload the system?** → This is the retry-storm risk; circuit breakers exist specifically to prevent one failing dependency from cascading into a broader outage.

> **[PLACEHOLDER]** The article mentions identifying failure modes as "one of the most useful exercises this week" but does not publish the actual failure-mode table/list it produced. The points above are the concrete failure-handling content that *is* in the article.

## 8. Future Improvements

> **[PLACEHOLDER]** The article does not include a "future improvements" or "what's next for this system" section (its own "What's Next" heading covers next week's topic — replication/consistency — not extensions to the Payment API design). Nothing is listed here to avoid inventing scope the article doesn't cover.
