# Distributed Rate Limiter
 
A Redis-backed rate limiter built with Java 21 and Spring Boot, supporting two interchangeable algorithms — fixed window and token bucket — swappable via config with no code changes.
 
## Stack
 
Java 21 · Spring Boot 3 · Redis · Maven · JUnit 5
 
## Setup
 
**1. Install and start Redis locally (no Docker required):**
 
```bash
# Ubuntu/Debian
sudo apt install redis-server -y && sudo systemctl start redis-server
 
# Arch
sudo pacman -S redis && sudo systemctl start redis
 
# macOS
brew install redis && brew services start redis
```
 
Verify: `redis-cli ping` → `PONG`
 
**2. Run the app:**
 
```bash
mvn spring-boot:run
```
 
**3. Test it:**
 
```bash
curl -H "X-User-Id: user1" http://localhost:8080/api/test
```
 
Requests within the configured limit return `200`; requests beyond it return `429 Too Many Requests`.
 
**4. Configure the algorithm** in `application.yml`:
 
```yaml
rate-limiter:
  algorithm: token-bucket   # or: fixed-window
  token-bucket:
    capacity: 50
    refill-tokens: 10
    refill-period-seconds: 1
```
 
**5. Run tests:**
 
```bash
mvn test
```
 
Tests run against a real local Redis instance rather than mocks, so they validate actual atomic behavior, not stubbed responses.
 
## Architecture Note
 
The token bucket algorithm is implemented as a single Redis Lua script (`refill + consume`) rather than separate `GET`/`SET` calls from the application. Redis executes Lua scripts single-threaded, so this makes the read-refill-consume sequence atomic across concurrent requests **and** across multiple app instances hitting the same Redis — no application-level locking needed, no race condition between two instances both reading the same "10 tokens left" state and both allowing a request. This is the piece that makes the limiter correct under real distributed, concurrent load rather than just single-process load.
 
## Benchmarks
 
All runs: `wrk -t4 -c100 -d30s`, local machine.
 
**1. Correctness under single-bucket contention** — every request sent with the same `X-User-Id`, so ~700k requests concurrently raced for one bucket's tokens.
 
| Config (capacity / refill per sec) | Requests sent | Expected allowed (capacity + refill×30s) | Actual allowed |
|---|---|---|---|
| 5000 / 1000 | 697,360 | 35,000 | 35,000 |
| 50 / 10 | 675,565 | 350 | 350 |
 
Both runs matched the theoretical maximum exactly — zero overcounting despite ~23k req/s of concurrent contention on a single bucket, confirming the Lua script's atomicity holds under load.
 
**2. Multi-user throughput** — requests spread across 1000 distinct `X-User-Id` values (config: 50 capacity / 10 refill per sec), so contention is spread across 1000 independent buckets instead of one.
 
```
Requests/sec: 24,481.25
Avg latency:  4.11ms  (stdev 2.28ms, max 29.98ms)
Requests sent: 734,640 in 30s
Allowed: 345,757 (theoretical ceiling across 1000 users: 350,000)
```
 
Latency and its variance dropped sharply compared to the single-bucket run (4.11ms vs 7.02ms avg, 2.28ms vs 27.41ms stdev) since requests no longer serialize behind one Redis key.
 
## Endpoints
 
| Endpoint | Description |
|---|---|
| `GET /api/test` | Demo endpoint, requires `X-User-Id` header, enforces the configured rate limit |
| `GET /metrics` | Returns cumulative allowed/rejected request counts |
 
## Possible Extensions
 
Not built, but the natural next steps for a production version: sliding window log/counter algorithm, per-endpoint (not just per-user) limits, Redis Cluster for high availability, and a circuit breaker for when Redis itself is unavailable.
