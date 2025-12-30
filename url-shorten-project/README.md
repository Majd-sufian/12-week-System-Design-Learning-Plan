# URL Shortener — System Design (Week 1)

## 1. Problem Statement

Design a highly available and low-latency URL shortener that maps short keys to long URLs and redirects users efficiently under read-heavy traffic.

## 2. Requirements

### Functional
- Create short URLs from long URLs
- Redirect users using short keys

### Non-Functional
- Low latency (read-heavy)
- High availability
- Horizontal scalability
- Fault tolerance
- Optional analytics (eventually consistent)

## 3. Scale Assumptions

- **Writes:** ~100k/day
- **Reads:** ~1M/day
- **Read/write ratio:** ~10:1
- **Peak read QPS:** ~12 req/sec

System is read-heavy; redirect path must be optimized.

## 4. High-Level Architecture

- Stateless API servers behind a load balancer
- Redis cache for hot `shortKey → longURL` lookups
- PostgreSQL for durable storage
- Async analytics processing

### Redirect Flow
1. Request hits API
2. Cache lookup
3. Cache miss → DB lookup → cache populate
4. Redirect response returned
5. Analytics processed asynchronously

## 5. Data Model

| Column | Type | Description |
|--------|------|-------------|
| shortKey | VARCHAR(8) | Primary Key |
| longUrl | TEXT | Original URL |
| redirectCount | INT | Analytics counter |

- Primary key optimized for redirect lookups
- Cache used to reduce DB load

## 6. Key Design Decisions

**ID Generation: Random Base62 keys**
→ Short URLs, low collision probability, DB-enforced uniqueness

**Database: PostgreSQL**
→ Strong consistency, simple schema, sufficient at current scale

**Caching: Redis**
→ Low-latency redirects, read scalability

**Async Analytics:**
→ Redirect latency prioritized over exact counter accuracy

## 7. Bottlenecks & Failure Handling

- API scale via horizontal scaling
- Cache failures fall back to DB
- DB protected with backups and replication
- Collisions handled via retry

## 8. Future Improvements

- URL expiration
- Custom aliases
- Rate limiting