# APIs & Service Architecture — Notes (Week 5)

> **Format note:** unlike Weeks 1-4, this week's article is a conceptual discussion (REST vs. GraphQL vs. gRPC, API versioning, multi-client design) rather than a single concrete system being designed end-to-end. There's no Functional/Non-Functional requirements list, no scale assumptions, and no data model in the source material, so forcing this into the usual 8-section design-doc template would mean inventing sections that don't exist in the article. This is a condensed notes doc instead, built only from what the article actually covers.

## 1. Overview

Week 5 shifted focus from how systems store and process data to how different clients and services communicate with them. Main goals:
- Understand the differences between REST, GraphQL, and gRPC
- Learn to think about API design as part of system architecture
- Understand API versioning and why it matters
- Design an API that can support multiple clients (web and mobile)
- Redesign an existing API with scalability and maintainability in mind

Core theme: **an API is much more than a collection of endpoints — it's a contract between systems.**

## 2. REST vs GraphQL vs gRPC

There's no universally "best" API technology — the right choice depends on the communication pattern and requirements.

**REST**
- Resource-oriented, uses HTTP methods (GET, POST, PUT, PATCH, DELETE)
- Example: `GET /users/123`
- Simple, widely supported, works well for public-facing APIs

**GraphQL**
- The client requests exactly the data it needs, instead of the server defining fixed response shapes per endpoint
- Useful when different clients (e.g. mobile vs. web) have very different data requirements
- Adds complexity around query complexity, caching, authorization, monitoring, and preventing expensive queries

**gRPC**
- Designed for service-to-service communication rather than public APIs
- Uses Protocol Buffers, provides strongly typed contracts between services
- Example flow: `Order Service → gRPC call → Payment Service`

**Takeaway:** REST, GraphQL, and gRPC aren't competitors where one replaces the others — they solve different communication problems, and a single system can use more than one at once (e.g. REST for web/mobile clients, gRPC between internal services).

## 3. API Versioning

APIs often outlive the code that created them. Once clients depend on a contract, changing it can break them.

Example: `GET /api/v1/users/123` returns `{"id": 123, "name": "John"}`. A breaking change to the response shape is introduced as `GET /api/v2/users/123` instead of mutating v1 — letting older clients keep working on v1 while newer clients migrate to v2.

**Takeaway:** the lesson isn't "just use /v1 and /v2" — it's that API contracts need to evolve without unnecessarily breaking existing consumers.

## 4. Designing a Multi-Client API

Design exercise: a system serving both web and mobile clients.

- Web clients: large screen, fast network, more bandwidth, more complex UI
- Mobile clients: limited bandwidth, higher latency, smaller payload requirements, unreliable network connections

This raises the question: should every client receive exactly the same data? Not necessarily.

**Trade-off considered:** a single REST API serving all clients is simple and easy to maintain initially, but as clients diverge, the API can start returning too much data (wasteful for mobile) or too little (extra round-trips for others). This is one reason GraphQL can become attractive for multi-client systems — though the article is explicit that the point isn't to reach for GraphQL automatically, but to recognize the trade-off between simplicity and flexibility.

## 5. API as a Contract

When another system consumes an API, it depends on: request format, response structure, error behavior, authentication, performance expectations, and versioning. Changing an API therefore isn't just a code change — it can be a system-wide change. API design should consider not just how an endpoint works today, but how it might evolve.

## 6. Redesigning an Existing API — Guiding Questions

Rather than only asking "does this endpoint work?", the redesign exercise reframed the question around:
- Who consumes this API?
- What data does each client actually need?
- Which operations are read-heavy?
- What happens when the API evolves?
- Which changes would break existing clients?
- Should this communication use REST, GraphQL, or gRPC?
- How should errors be represented?
- How should the API be versioned?

## 7. Reflection

Before this week, API design was mostly thought about from the perspective of implementing endpoints. This week reframed it as communication between systems — the technology choice (REST/GraphQL/gRPC) is only one part of the decision; the bigger questions are who's consuming the API, what they need, how it will evolve, and what happens once hundreds of clients depend on it.

## What's Next — Week 6

Message queues, event-driven architecture, Kafka, asynchronous processing, and designing systems that don't need every operation to happen synchronously.
