# Order Booking & Portfolio API

Backend take-home submission for the Senior Backend Developer assessment.

This service models a small trading desk workflow where traders place BUY and SELL orders, maintain portfolio holdings, and evaluate their exposure against benchmark baskets.

## Submission summary

- Java 17
- Spring Boot 2.7
- Spring Web + Spring Data JPA
- H2 relational database
- Relational schema owned by `schema.sql`
- Pure Java overlap engine with no database or framework dependency

## Scope delivered

- Place BUY and SELL orders
- Fill pending orders
- Cancel pending orders
- View trader portfolio
- View sector overlap against benchmark baskets
- Seed or top up portfolio holdings through an add-position endpoint
- Unit tests for overlap logic and order business rules
- Endpoint-level integration test coverage included in the project

## API surface

| Endpoint | Purpose |
| --- | --- |
| `POST /api/orders` | Place a new order |
| `POST /api/orders/{orderId}/fill` | Fill a pending order |
| `POST /api/orders/{orderId}/cancel` | Cancel a pending order |
| `GET /api/traders/{traderId}/portfolio` | Get holdings and sector totals |
| `GET /api/traders/{traderId}/sector-overlap` | Compare holdings to benchmark baskets |
| `POST /api/traders/{traderId}/portfolio/positions` | Add holdings directly to a trader portfolio |

## Business rules implemented

- A trader can have at most 3 orders in `PENDING` state at any time.
- A `SELL` order is rejected if the trader does not hold enough shares.
- Only a `PENDING` order can move to `FILLED`.
- Only a `PENDING` order can move to `CANCELLED`.
- Filling a `BUY` increases holdings.
- Filling a `SELL` decreases holdings.
- Holdings that reach zero are removed from the portfolio table.
- Risk flag is `HIGH` for overlap `>= 60%`, `MEDIUM` for overlap `>= 40%`, and `LOW` otherwise.

## Key design decisions

- `schema.sql` is the source of truth for tables, constraints, indexes, and enum-like checks.
- A dedicated `traders` table is used to coordinate trader-level locking and protect business rules under concurrent requests.
- Order and portfolio updates are handled inside transactional service methods.
- Repositories use pessimistic locking where needed to avoid race conditions around pending-order limits and holdings updates.
- Controllers stay thin; validation and business rules live in the service layer.
- Sector overlap logic is isolated in `SectorOverlapCalculator`, making it deterministic and easy to test independently.

## Assumptions

- The assessment’s "Add to Portfolio" action is exposed as `POST /api/traders/{traderId}/portfolio/positions`, since holdings are trader-specific.
- Trader, stock, and sector identifiers are normalized to uppercase before persistence.
- Filling a SELL re-validates holdings, so an order that was valid when placed can still fail later if the trader’s available shares changed before fill time.
- Zero-quantity positions are deleted rather than stored as empty holdings.

## Project structure

- `src/main/java/com/assessment/orderbooking/api` contains REST controllers, DTOs, and exception handling.
- `src/main/java/com/assessment/orderbooking/service` contains business workflows.
- `src/main/java/com/assessment/orderbooking/persistence` contains JPA entities and repositories.
- `src/main/java/com/assessment/orderbooking/domain` contains framework-independent domain logic, including overlap analysis.
- `src/main/resources/schema.sql` defines the relational schema.

## How to run

Start the application:

```powershell
gradle bootRun
```

Run the test suite:

```powershell
gradle test
```

The application starts on `http://localhost:8080` and initializes an in-memory H2 database from `src/main/resources/schema.sql`.

If you prefer wrapper-based commands, run `gradle wrapper` once and then use `gradlew.bat`.

## Example walkthrough

### 1. Seed a trader portfolio

```http
POST /api/traders/T001/portfolio/positions
Content-Type: application/json

{
  "stock": "NVDA",
  "sector": "TECH",
  "quantity": 100
}
```

Example response:

```json
{
  "traderId": "T001",
  "stock": "NVDA",
  "sector": "TECH",
  "quantity": 100
}
```

### 2. Place a SELL order

```http
POST /api/orders
Content-Type: application/json

{
  "traderId": "T001",
  "stock": "NVDA",
  "sector": "TECH",
  "quantity": 25,
  "side": "SELL"
}
```

Example response:

```json
{
  "orderId": 1,
  "traderId": "T001",
  "stock": "NVDA",
  "sector": "TECH",
  "quantity": 25,
  "side": "SELL",
  "status": "PENDING"
}
```

### 3. Fill the order

```http
POST /api/orders/1/fill
```

Example response:

```json
{
  "orderId": 1,
  "traderId": "T001",
  "stock": "NVDA",
  "sector": "TECH",
  "quantity": 25,
  "side": "SELL",
  "status": "FILLED"
}
```

### 4. Fetch the updated portfolio

```http
GET /api/traders/T001/portfolio
```

Example response:

```json
{
  "traderId": "T001",
  "positions": {
    "NVDA": 75
  },
  "sectorBreakdown": {
    "TECH": 75
  }
}
```

### 5. Evaluate benchmark overlap

```http
GET /api/traders/T001/sector-overlap
```

Example response:

```json
{
  "overlaps": [
    { "basket": "TECH_HEAVY", "overlap": "33.33%" },
    { "basket": "FINANCE_HEAVY", "overlap": "0.00%" },
    { "basket": "BALANCED", "overlap": "0.00%" }
  ],
  "dominantBasket": "TECH_HEAVY",
  "riskFlag": "LOW"
}
```

## Error handling

Validation and business-rule violations return structured error responses with timestamp, HTTP status, error label, message, and request path.

Example:

```json
{
  "timestamp": "2026-04-26T12:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Trader T001 already has 3 pending orders.",
  "path": "/api/orders"
}
```

## Testing and verification

- `SectorOverlapCalculatorTest` verifies the pure overlap logic and risk classification.
- `OrderServiceTest` verifies key order lifecycle and validation rules.
- `OrderFlowIntegrationTest` covers the end-to-end HTTP flow through the Spring layer.

Verification completed in this environment:

- Main application sources compiled successfully.
- Unit tests for overlap and order business rules passed locally.
- The full Spring integration test suite was included but not executed here because the local environment did not provide a working Gradle runtime plus embedded database runtime jar.

## Out of scope

- Authentication and authorization
- Audit history and reporting endpoints
- API documentation generation such as OpenAPI/Swagger
- Retry and backoff strategy for lock-contention handling
- External database profile for production deployment

Those items are valuable production additions, but I kept this submission focused on correctness, concurrency safety, clarity, and testability around the assessment’s core domain.
