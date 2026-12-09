# Book Catalog Service (Tasks 01 & 02)

A Spring Boot REST service built across two tasks:
- **Task 01 — First REST controller**: `@RestController` routes returning JSON DTOs (`BookResponse`, `ServiceStatusResponse`) rather than internal domain entities, runnable with a single command.
- **Task 02 — Services and validation**: HTTP-only controllers, **constructor injection** across layers (`BookController` → `BookCatalogService` → `CatalogPolicyService`), **Bean Validation** on request bodies (`CreateBookRequest`, `BorrowBookRequest`), and a centralized `@RestControllerAdvice` JSON error handler (`GlobalExceptionHandler`).

## Prerequisites

- **Java 21+** (verified with JDK 25)
- No external database or environment variables required; Maven Wrapper (`mvnw` / `mvnw.cmd`) is included so Maven does not need to be pre-installed.

## Run with a single command

From the project root:

- **macOS / Linux:**
  ```bash
  ./mvnw spring-boot:run
  ```
- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```

The service starts on `http://localhost:8080`.

## Run tests

```bash
./mvnw test
```
*(or `.\mvnw.cmd test` on Windows)*

## Documented Endpoints

### 1. Health Check
- `GET /api/health`
- Returns `ServiceStatusResponse` DTO.

```bash
curl http://localhost:8080/api/health
```

### 2. List Books (with optional author filter)
- `GET /api/books`
- `GET /api/books?author={query}`
- Returns `List<BookResponse>` DTOs.

```bash
curl http://localhost:8080/api/books
curl "http://localhost:8080/api/books?author=kleppmann"
```

### 3. Get Book by ID
- `GET /api/books/{id}`
- Returns `BookResponse`, or `404 Not Found` JSON if missing.

```bash
curl http://localhost:8080/api/books/1
```

### 4. Create Book (Bean Validation + Duplicate ISBN Business Rule)
- `POST /api/books`
- Validates `CreateBookRequest` (`title` 1–120 chars, `author` 2–80 chars, `isbn` 10–17 digits/hyphens, `publishedYear` 1450–2100).
- `CatalogPolicyService` rejects duplicate ISBNs with `409 Conflict` JSON.

```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Effective Java","author":"Joshua Bloch","isbn":"978-0134685991","publishedYear":2018,"available":true}'
```

### 5. Borrow & Return a Book (Bean Validation + Service State Transitions)
- `POST /api/books/{id}/borrow`
  - Validates `BorrowBookRequest` (`borrowerEmail` valid `@Email`, `days` between `1` and `30`).
  - Returns `BorrowReceiptResponse` with computed `dueDate`, or `409 Conflict` JSON if already unavailable.
- `POST /api/books/{id}/return`
  - Marks the book available again and returns the updated `BookResponse` DTO.

```bash
curl -X POST http://localhost:8080/api/books/1/borrow \
  -H "Content-Type: application/json" \
  -d '{"borrowerEmail":"reader@example.com","days":14}'

curl -X POST http://localhost:8080/api/books/1/return
```

### Example JSON Validation Error Response (`400 Bad Request`)

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "borrowerEmail: borrowerEmail must be a valid email address; days: days must not exceed 30",
  "path": "/api/books/1/borrow",
  "timestamp": "2026-12-09T13:30:00Z",
  "fieldErrors": [
    { "field": "borrowerEmail", "message": "borrowerEmail must be a valid email address" },
    { "field": "days", "message": "days must not exceed 30" }
  ]
}
```

## What I Did & Design Decisions

1. **HTTP-Only Controllers (`BookController`, `HealthController`)**:
   - Controllers contain zero business rules—no ISBN checks, availability transitions, or date calculations. They only map HTTP routes, trigger `@Valid` on request bodies, delegate to `BookCatalogService`, and return HTTP responses.
2. **Constructor Injection Across Layers**:
   - `BookController` receives `BookCatalogService` via its constructor, and `BookCatalogService` receives `CatalogPolicyService` via its constructor—keeping dependencies explicit, immutable (`final`), and directly unit-testable (`BookCatalogServiceTest`).
3. **DTOs vs Internal Entities (`Book`)**:
   - `Book` holds internal-only fields (`internalCostCents`, `supplierNotes`, `borrowerEmail`, `createdAt`) that are omitted from `BookResponse` and `BorrowReceiptResponse`.
4. **Two-Layer Validation & Centralized JSON Error Handler**:
   - Jakarta Bean Validation validates request DTO constraints before controller methods execute.
   - `CatalogPolicyService` enforces domain rules (unique ISBN, borrow/return eligibility, due-date calculation).
   - `GlobalExceptionHandler` (`@RestControllerAdvice`) turns validation failures (`400`), malformed JSON (`400`), type mismatches (`400`), missing books (`404`), and state/ISBN conflicts (`409`) into consistent `ErrorResponse` JSON payloads.
