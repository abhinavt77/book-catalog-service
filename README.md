# Book Catalog Service

I built this Spring Boot REST API for Task 01 (First REST controller) and Task 02 (Services and validation). It manages a small in-memory book catalog with JSON endpoints, request body validation, and structured JSON error responses.

## Requirements

- Java 21 or newer (I ran and tested this on JDK 25)
- No database or external config needed. I included the Maven Wrapper (`mvnw` and `mvnw.cmd`), so Maven doesn't need to be installed globally.

## How to run

Run the service from the project root with a single command:

On macOS / Linux:
```bash
./mvnw spring-boot:run
```

On Windows (PowerShell or CMD):
```powershell
.\mvnw.cmd spring-boot:run
```

Once it starts, the API is available at `http://localhost:8080`.

To run the tests:
```bash
./mvnw test
```
(or `.\mvnw.cmd test` on Windows)

## Endpoints

### Health check
`GET /api/health`

```bash
curl http://localhost:8080/api/health
```

### List books (optional author filter)
`GET /api/books`
`GET /api/books?author=kleppmann`

```bash
curl http://localhost:8080/api/books
curl "http://localhost:8080/api/books?author=kleppmann"
```

### Get a single book
`GET /api/books/{id}`

Returns the book DTO, or a `404` JSON error if the id doesn't exist.

```bash
curl http://localhost:8080/api/books/1
```

### Add a new book
`POST /api/books`

Validates the request body (`title`, `author`, `isbn` matching 10-17 digits/hyphens, `publishedYear` between 1450 and 2100) and rejects duplicate ISBNs with `409 Conflict`.

```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Effective Java","author":"Joshua Bloch","isbn":"978-0134685991","publishedYear":2018,"available":true}'
```

### Borrow and return a book
`POST /api/books/{id}/borrow`
`POST /api/books/{id}/return`

Borrowing validates `borrowerEmail` and `days` (1 to 30) on the request body, marks the book unavailable, and returns a receipt with the due date. Trying to borrow an already borrowed book returns `409 Conflict`.

```bash
curl -X POST http://localhost:8080/api/books/1/borrow \
  -H "Content-Type: application/json" \
  -d '{"borrowerEmail":"reader@example.com","days":14}'

curl -X POST http://localhost:8080/api/books/1/return
```

If validation fails, the global exception handler returns `400 Bad Request` with a `fieldErrors` list:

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

## What I did and decisions I made

- **DTOs instead of returning the entity:** My `Book` class has internal fields (`internalCostCents`, `supplierNotes`, `borrowerEmail`, `createdAt`) that callers shouldn't see. Instead of exposing `Book` directly, the endpoints return `BookResponse` and `BorrowReceiptResponse` records.
- **Keeping controllers HTTP-only:** `BookController` and `HealthController` only map routes, trigger `@Valid` on incoming JSON, and return HTTP status codes. All catalog logic (duplicate ISBN checks, availability rules, due date calculation) sits in `BookCatalogService` and `CatalogPolicyService`.
- **Constructor injection:** I wired `BookCatalogService` into `BookController` and `CatalogPolicyService` into `BookCatalogService` through constructors instead of field injection. That also made it easy to write plain unit tests in `BookCatalogServiceTest` without booting Spring.
- **In-memory storage:** I used a `ConcurrentHashMap` seeded with 3 books at startup instead of a database so the app starts cleanly with one command and needs no setup.
- **JSON error handling:** I added `GlobalExceptionHandler` with `@RestControllerAdvice` so missing books (`404`), conflicts (`409`), malformed JSON (`400`), bad path types (`400`), and Bean Validation failures (`400`) all return the same `ErrorResponse` shape.
