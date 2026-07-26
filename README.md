# Concurrent Seat Booking System

A robust, high-performance ticket and seat reservation system built in Java that prevents double bookings (race conditions) under high concurrency. 

## Features & Implementation Steps
1. **Prepared Statements**: Fully parameterized SQL queries prevent SQL injection attacks.
2. **JDBC Row-level Locking**: Uses `SELECT ... FOR UPDATE` inside a database transaction to lock the specific seat row in MySQL.
3. **Transaction Management**: Configured with `READ COMMITTED` isolation level, managing transactional integrity with manual `commit()` and `rollback()`.
4. **Redis Pre-locking (Temporary Holds)**: Uses Redis with a 5-minute Time-to-Live (TTL) key (`seat:{seatId}:locked`) to handle quick locks before writing to MySQL, saving DB load.
5. **Connection Pooling**: Integrated with HikariCP for high-efficiency database connections.
6. **Multi-threaded Testing**: Simulates 20 concurrent threads attempting to book the same seat at the exact same millisecond.
7. **Containerization**: Configured with Docker & Docker Compose to run Java App, MySQL, and Redis with proper network integration.

---

## Architecture Diagram & Flow

```mermaid
sequenceDiagram
    autonumber
    actor User1 as Thread 1 (Alice)
    actor User2 as Thread 2 (Bob)
    participant Redis as Redis Cache
    participant MySQL as MySQL Database

    User1->>Redis: 1. Try to set seat:1:locked (NX, PX 300s)
    User2->>Redis: 2. Try to set seat:1:locked (NX, PX 300s)
    Redis-->>User1: Lock Acquired (OK)
    Redis-->>User2: Lock Rejected (Null)
    Note over User2: Bob aborts with<br/>SeatAlreadyBookedException!

    rect rgb(220, 240, 255)
        Note over User1, MySQL: Database Transaction Started
        User1->>MySQL: 3. SELECT * FROM seats WHERE seat_id = 1 FOR UPDATE (Locks Row)
        MySQL-->>User1: Seat is AVAILABLE
        User1->>MySQL: 4. UPDATE seats SET status = 'BOOKED' WHERE seat_id = 1
        User1->>MySQL: 5. INSERT INTO bookings (user_id, seat_id) VALUES (alice, 1)
        User1->>MySQL: 6. Commit Transaction (Releases Row Lock)
    end

    User1->>Redis: 7. Delete seat:1:locked
```

---

## Getting Started

### Prerequisites
- Docker & Docker Compose installed
- Or local Java 17+, MySQL, and Redis configurations

### Running via Docker Compose
To build and start the entire stack (including running the 20-thread concurrency test):

```bash
docker-compose up --build
```

You will see log outputs showing:
1. MySQL database and Redis startup.
2. The Java application resetting Seat ID 1 to `AVAILABLE`.
3. 20 concurrent threads starting at the same time.
4. Exactly **1 successful booking** and **19 failures** due to Redis pre-locks or MySQL transactional locking.
5. Clean cleanup of pools.

### Running Locally (IntelliJ IDEA)
1. **Initialize Database**: Run the commands in `schema.sql` on your local MySQL.
2. **Start Redis**: Run a local Redis instance on port 6379.
3. **Configure Environment Variables**:
   - `DB_HOST=localhost`
   - `DB_PORT=3306`
   - `DB_NAME=hotel_db`
   - `DB_USER=root`
   - `DB_PASSWORD=mallick2005`
   - `REDIS_HOST=localhost`
   - `REDIS_PORT=6379`
4. Run `com.concurrent.booking.ConcurrencyTest` in IntelliJ to execute the concurrency test.
5. Run `com.concurrent.booking.App` to start the interactive CLI application.

---

## Edge Case Testing Checklist
- **Double click / Fast-submit booking**: Test double submission from the same user. Checked using Redis locking.
- **Race conditions**: Test multiple users booking the same seat. Checked using MySQL `SELECT ... FOR UPDATE` row locks.
- **Redis Outages**: Fallback to direct DB locking if Redis is down (handled gracefully with try/catch).
- **TTL Expiry**: Test that the Redis lock expires after 5 minutes (300,000ms) if the booking is not completed.
