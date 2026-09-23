# 12-week-System-Design-Learning-Plan

## Projects

### Week 1: URL Shortener
- **url-shorten-project**: URL shortener built with Spring Boot and Kotlin
  - Functional Requirements: Generate short URLs, redirect to original URLs
  - Non-functional: Low latency with Redis caching, high availability
  - Features: Analytics tracking (redirect count), collision handling, Base62 encoding

### Week 2: Storage & Retrieval — User Profile Service
- **user-profile-service**: User profile CRUD service built with Spring Boot and Kotlin
  - Functional Requirements: Create, retrieve, update, and delete user profiles
  - Non-functional: Low latency (read-heavy), high availability, fault tolerance
  - Features: Cache-aside reads on Redis (full user object), invalidate-on-write cache strategy, PostgreSQL/H2 as source of truth

### Week 3: Caching — Product Catalog
- **product-catalog-service**: High-traffic product catalog built with Spring Boot and Kotlin
  - Functional Requirements: View, search, and update products; view featured/trending products
  - Non-functional: Very low latency, high read throughput, scalability under heavy traffic
  - Features: Cache-aside pattern with 5-minute TTL, Redis caching layer, PostgreSQL/H2 as source of truth

### Week 4: Reliability, Failures & Payment API
- **payment-api**: Design doc only (no implementation) — a simplified payment processing API
  - Focus: idempotency keys, timeouts, retries, circuit breakers, reliability vs. availability
  - Key decision: idempotency-key-based duplicate charge prevention

### Week 5: APIs & Service Architecture
- **apis-service-architecture**: Condensed notes (not a full design doc — the article is conceptual, not a single system)
  - Topics: REST vs GraphQL vs gRPC trade-offs, API versioning, multi-client API design, APIs as contracts

### Week 6: Async & Messaging — Order Processing System
- **order-processing-system**: Design doc only (no implementation) — an asynchronous order processing system
  - Focus: queues vs pub/sub, delivery guarantees (at-least-once + idempotent consumers), retries with backoff/jitter, dead letter queues, message ordering
  - Key decision: synchronous order creation + asynchronous payment/inventory/email processing via a queue