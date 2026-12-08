# Book Catalog Service (Task 01: First REST Controller)

A lightweight Spring Boot REST service exposing JSON endpoints backed by DTOs rather than internal domain entities.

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
- Returns service status as a `ServiceStatusResponse` DTO.

```bash
curl http://localhost:8080/api/health
```

Example response:
```json
{
  "status": "UP",
  "service": "book-catalog-service",
  "timestamp": "2026-12-08T17:00:00Z"
}
```

### 2. List Books (with optional author filter)
- `GET /api/books`
- `GET /api/books?author={query}`
- Returns `List<BookResponse>` DTOs.

```bash
curl http://localhost:8080/api/books
curl "http://localhost:8080/api/books?author=kleppmann"
```

Example response:
```json
[
  {
    "id": 1,
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "isbn": "978-0132350884",
    "publishedYear": 2008,
    "available": true
  }
]
```

### 3. Get Book by ID
- `GET /api/books/{id}`
- Returns a `BookResponse` DTO, or HTTP `404 Not Found` with an `ErrorResponse` DTO if the ID does not exist.

```bash
curl http://localhost:8080/api/books/1
```

### 4. Create Book
- `POST /api/books`
- Validates a `CreateBookRequest` DTO and returns HTTP `201 Created` with a `Location` header and the created `BookResponse` DTO (or HTTP `400 Bad Request` on validation failure).

```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Effective Java","author":"Joshua Bloch","isbn":"978-0134685991","publishedYear":2018,"available":true}'
```

## What I Did & Design Decisions

1. **DTOs over Entities (`BookResponse` vs `Book`)**:
   - The internal `Book` model (`com.upstart.catalog.model.Book`) includes internal fields (`internalCostCents`, `supplierNotes`, `createdAt`).
   - Controllers return `BookResponse` Java records (`com.upstart.catalog.dto.BookResponse`), keeping internal fields decoupled from the public JSON contract.
2. **In-Memory Seeded Store**:
   - `BookCatalogService` uses a thread-safe `ConcurrentHashMap` seeded with 3 sample books on startup so the service can be built, run, and tested in one command with zero external setup.
3. **Structured JSON Error Responses**:
   - `GlobalExceptionHandler` (`@RestControllerAdvice`) converts missing-resource (`404`) and validation (`400`) errors into consistent `ErrorResponse` DTOs.
4. **Maven Wrapper**:
   - Included `mvnw` / `mvnw.cmd` so reviewers can run the app with a single command regardless of whether Maven is installed globally.
