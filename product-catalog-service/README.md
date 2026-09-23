# High-Traffic Product Catalog — System Design (Week 3)

## 1. Problem Statement

Design a simplified high-traffic product catalog (similar to what platforms like Amazon or Shopify might use) that serves product reads at very low latency without overwhelming the primary database, using caching as the main lever.

## 2. Requirements

### Functional
- View products
- Search products
- Update product details
- View featured / trending products

### Non-Functional
- Very low latency
- High read throughput
- High availability
- Scalability under heavy traffic
- Fault tolerance

## 3. Scale Assumptions

> **[PLACEHOLDER]** The article does not give concrete traffic numbers for this system (no requests/day, QPS, or read/write ratio like Weeks 1 and 2). It only describes the system qualitatively as "high-traffic," with reads "in the millions" for a given product and the majority of requests served from Redis rather than the database. No specific figure should be assumed beyond what's stated here.

## 4. High-Level Architecture

- Stateless API servers behind a load balancer
- PostgreSQL as the primary data store
- Redis as the caching layer
- Cache-aside strategy for reads

The majority of requests are served directly from Redis, dramatically reducing pressure on the database.

### Redirect/Read Flow (cache-aside)
1. Request arrives
2. Check cache
3. **Hit** → return cached data
4. **Miss** → query database → store result in cache → return response

## 5. Data Model

| Column | Type | Description |
|--------|------|-------------|
| id | Long (auto-generated) | Primary Key |
| name | VARCHAR | Product name |
| description | VARCHAR | Product description |
| price | DECIMAL | Product price |
| category | VARCHAR | Product category |
| trending | BOOLEAN | Marks inclusion in the featured/trending list |
| createdAt | TIMESTAMP | Set on creation |
| updatedAt | TIMESTAMP | Updated on every write |

> **Note:** the article does not include an explicit schema/data-model section for this system (unlike Weeks 1 and 2). The table above reflects the entity actually implemented in code, built to support the stated functional requirements (view/search/update/featured), not a claim from the article.

## 6. Key Design Decisions

**Database: PostgreSQL**
→ Source of truth; strong consistency for writes.

**Caching: Redis, cache-aside pattern**
→ "Cache is easy to add, but difficult to keep correct." The cache-aside pattern is simple, common in production systems, and easy to implement with Redis: check cache → on miss, query DB → store in cache → return response. Cache is treated as an optimization layer, not the source of truth.

**What to cache:**
- Good candidates: product details, product lists, trending products, frequently viewed items
- Less ideal candidates: rapidly changing inventory, real-time stock counts, frequently updated pricing
→ "The more dynamic the data, the harder caching becomes." In the implementation, single product lookups and the featured/trending list are cached; free-text search is not cached, since its query space is effectively unbounded.

**TTL (Time To Live): 5-minute expiry example**
→ Instead of caching forever, entries expire automatically. Benefits: simpler invalidation, prevents very stale data, less cache-management complexity. Trade-off: slightly outdated data may temporarily exist. The implementation uses this 5-minute TTL for both the per-product cache and the featured list.

## 7. Bottlenecks & Failure Handling

- **Redis fails** → the database still serves requests (degraded latency, correct data)
- **API instance crashes** → traffic is routed elsewhere by the load balancer
- **Traffic spikes** → stateless services scale horizontally

Reliability here comes from graceful degradation: even if performance drops, the system continues functioning correctly.

## 8. Future Improvements

- Cache invalidation triggered by inventory/price change events rather than TTL alone
- Read replicas for the primary database
- Smarter caching for search (e.g., caching popular query results only)
