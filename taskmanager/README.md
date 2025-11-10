# TaskManager

## Overview
Simple Task Management REST API (in-memory). Supports create, update, delete, get, and list with filters and sorting.

## Run
Requirements: Java 17+, Gradle

Build and run:
./gradlew bootRun
Run tests:
./gradlew test


API endpoints:
- POST `/api/tasks` - create (JSON body)
- GET `/api/tasks` - list with optional query params:
  - `status` (PENDING, IN_PROGRESS, COMPLETED)
  - `priority` (LOW, MEDIUM, HIGH)
  - `dueFrom` and `dueTo` (YYYY-MM-DD)
  - `sortBy` (DUE_DATE, PRIORITY, ID)
  - `order` (ASC, DESC)
- GET `/api/tasks/{id}` - get
- PUT `/api/tasks/{id}` - update
- DELETE `/api/tasks/{id}` - delete

## Design notes
- In-memory repository (`ConcurrentHashMap`) for simplicity and testability.
- Service layer contains business logic, filtering and sorting using Java Streams.
- Controller handles HTTP mapping and validation.
- DTOs separate API model from internal model (easy to replace with persistence later).
- Unit tests cover service behaviors.

## Next steps / extensions
- Add persistence (JPA + DB).
- Add pagination.
- Add concurrency controls (optimistic locking) if multi-threaded usage required.

## Curls

Create:

curl -X POST http://localhost:8080/api/tasks \
 -H "Content-Type: application/json" \
 -d '{"title":"Buy milk","description":"2L","priority":"HIGH","dueDate":"2024-12-01"}'


List all:

curl http://localhost:8080/api/tasks

Filter & sort:

curl "http://localhost:8080/api/tasks?priority=HIGH&sortBy=DUE_DATE&order=ASC"

Update:

curl -X PUT http://localhost:8080/api/tasks/1 \
 -H "Content-Type: application/json" \
 -d '{"title":"Buy milk today","status":"IN_PROGRESS"}'

Delete:

curl -X DELETE http://localhost:8080/api/tasks/1