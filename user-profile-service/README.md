# User Profile Service — System Design (Week 2)

## 1. Problem Statement

Design a user profile service that can create, retrieve, update, and delete user profiles reliably while keeping read latency low under a read-heavy workload.

## 2. Requirements

### Functional
- Create user profiles
- Retrieve user information
- Update user details
- Delete users

### Non-Functional
- Low latency (read-heavy system)
- High availability
- Scalability (growing user base)
- Fault tolerance
- Optional analytics

## 3. Scale Assumptions

- **Users created per day:** ~10,000
- **Reads per day:** ~1,000,000
- **Read/write ratio:** ~100:1
- **Average read QPS:** ~12 req/sec _(derived: 1,000,000 reads / 86,400 sec)_

This clearly indicates a read-heavy system, making caching and indexing critical.

## 4. High-Level Architecture

- Stateless API servers behind a load balancer
- PostgreSQL as the primary data store
- Redis for caching user profiles
- Optional analytics endpoints

Reads are optimized through caching, while writes remain strongly consistent.

### Flow
1. Create/Update/Delete → write to PostgreSQL (source of truth)
2. Read → check Redis cache first
3. Cache miss → query PostgreSQL → populate cache
4. Update/Delete → invalidate the cached entry

## 5. Data Model

| Column | Type | Description |
|--------|------|-------------|
| userId | Long (auto-generated) | Primary Key |
| name | VARCHAR | User profile field |
| address | VARCHAR | User profile field |
| metadata | TEXT | Free-form profile metadata |
| createdAt | TIMESTAMP | Set on creation |
| updatedAt | TIMESTAMP | Updated on every write |

> Note: the article names `userId`, profile fields (name, address, metadata), and creation/update timestamps as the core data model, but doesn't specify exact column types — the types above reflect the actual entity implemented in code, not a claim from the article.

### Where Indexes Fit
- The primary key index enables fast lookup by user ID
- Additional indexes are unnecessary unless new access patterns emerge (e.g., search by email)

This follows the DDIA lesson: indexes should be driven by real queries, not assumptions.

## 6. Key Design Decisions

**Database: PostgreSQL**
→ Strong consistency for writes, structured schema, sufficient at current scale

**Caching: Redis, cache the entire user object**
→ Cache key: `userId`. Cache value: full user profile. User profiles are relatively small, read requests usually need the full object, and this simplifies cache logic.

**Cache Invalidation: invalidate-on-write**
→ On update → invalidate cache. On delete → invalidate cache. Cache misses fall back to the database. This is the cache-aside pattern — simple and robust.

**Indexing: primary-key only**
→ No additional indexes added speculatively; only the primary key index is used until a real access pattern (e.g., lookup by email) requires one.

## 7. Bottlenecks & Failure Handling

- **Redis fails** → database still serves reads (slower, but correct) — cache is an optimization, not a dependency
- **API instance crashes** → load balancer routes traffic elsewhere (stateless servers)
- **Traffic spikes** → stateless services scale horizontally

## 8. Future Improvements

- Additional indexes if new access patterns emerge (e.g., search by email)
- Read replicas for further read scaling
- Formal analytics pipeline
