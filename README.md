# FlashKart

High-concurrency flash-sale backend built with **Java 21**, **Spring Boot 4.2**, **Spring Data JPA / Hibernate**, and **PostgreSQL 18**.

Focused on solving real-world backend problems: **preventing overselling/race conditions under concurrent load**, strict API contracts with DTOs and validation, clean global error handling, and verifiable concurrency benchmarks.

---

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.2.0 (Web, Data JPA, Validation)
- **ORM:** Hibernate 7.4 (`ddl-auto=validate`)
- **Database:** PostgreSQL 18 (`READ_COMMITTED` default isolation)
- **Testing:** JUnit 5, Spring Boot Test (`ExecutorService` + `CountDownLatch`)
- **Tooling:** Maven Wrapper, Lombok

---

## Concurrency Benchmark (50 Threads vs. 10 Items)

`OrderConcurrencyTest` spawns **50 concurrent threads** synchronized with a `CountDownLatch` starting gate, all calling `OrderService.placeOrder()` for `quantity = 1` on a product with `stock_quantity = 10`.

| Strategy | Initial Stock | Concurrent Threads | Orders Succeeded | Orders Failed | Remaining Stock in DB |
|---|---:|---:|---:|---:|---:|
| **Naive** (`@Transactional`, `READ_COMMITTED`, no lock) | 10 | 50 | **50** | **0** | **3** *(43 lost updates, oversold by 40)* |
| **Pessimistic Lock** (`@Lock(PESSIMISTIC_WRITE)`) | 10 | 50 | **10** | **40** | **0** *(0 overselling, 0 lost updates)* |

### Why Naive Failed
Under PostgreSQL's default `READ_COMMITTED` isolation level, multiple threads read `stock_quantity = 10` before any transaction commits, compute `9`, and overwrite each other. Even the `CHECK (stock_quantity >= 0)` constraint passes because every individual `UPDATE` writes a non-negative value (`9 >= 0`).

### How Pessimistic Locking Fixed It
`ProductRepository.findByIdForUpdate(...)` uses `@Lock(LockModeType.PESSIMISTIC_WRITE)`. On PostgreSQL, Hibernate emits:

```sql
select p1_0.id, p1_0.name, p1_0.price, p1_0.stock_quantity
from products p1_0
where p1_0.id = ?
for no key update of p1_0
```

Each transaction acquires a row-level lock before reading stock. Competing transactions block until the holder commits or rolls back, then read the updated committed `stock_quantity`. PostgreSQL's `FOR NO KEY UPDATE` protects stock updates without blocking concurrent foreign-key checks from `INSERT INTO orders`.

---

## API Endpoints

| Method | Endpoint | Description | Success | Error Responses |
|---|---|---|---|---|
| `GET` | `/api/products` | List all products | `200 OK` | — |
| `GET` | `/api/products/{id}` | Get product by ID | `200 OK` | `404 Not Found` |
| `POST` | `/api/products` | Create a product (validated DTO) | `201 Created` | `400 Bad Request` (per-field errors) |
| `POST` | `/api/orders` | Place an order (server-side total + row lock) | `201 Created` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |

### Error Response Format
- **`404 Not Found` / `409 Conflict`:**
  ```json
  {
    "status": 409,
    "message": "There is no sufficient stock",
    "timestamp": "2026-12-28T06:23:47.920613100Z"
  }
  ```
- **`400 Bad Request` (validation):**
  ```json
  {
    "status": 400,
    "errors": {
      "price": "must be greater than 0",
      "name": "must not be blank",
      "stockQuantity": "must be greater than or equal to 0"
    },
    "timestamp": "2026-12-27T14:40:56.158437500Z"
  }
  ```

---

## Database Schema (PostgreSQL)

```sql
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    stock_quantity INT NOT NULL CHECK (stock_quantity >= 0)
);

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES products(id),
    user_id VARCHAR(100) NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    total_amount NUMERIC(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---







## Run Locally

1. Ensure PostgreSQL is running with a database named `flashkart_db` and the schema above created.
2. Configure datasource credentials in `src/main/resources/application.properties`.
3. Start the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Run the 50-thread concurrency test:
   ```powershell
   .\mvnw.cmd test -Dtest=OrderConcurrencyTest
   ```

---

## Roadmap

- [x] Product & Order REST APIs with Java `record` DTOs and Jakarta Validation
- [x] Global exception handling (`@RestControllerAdvice`) for `400`, `404`, and `409`
- [x] 50-thread concurrency test reproducing overselling under `READ_COMMITTED`
- [x] Fix overselling with Pessimistic Locking (`PESSIMISTIC_WRITE`)
- [ ] Optimistic Locking comparison (`@Version`)
- [ ] Redis Cache-Aside for product reads + cache invalidation
- [ ] Redis Rate Limiter on `POST /api/orders` (`429 Too Many Requests`)
- [ ] Spring Security + JWT authentication
- [ ] Unit & slice tests (JUnit 5 + Mockito)
- [ ] Multi-stage `Dockerfile`, `docker-compose.yml`, and GitHub Actions CI
