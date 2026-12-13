# Gather — Event Ticket Booking System

Gather is a full-stack event discovery and ticket booking application built for the Event Ticket Booking System assessment. Users can discover upcoming events, register and sign in, reserve seats, view their bookings, and cancel eligible bookings. Administrators can publish and maintain events and expand seat capacity.

> **Verification status:** See [the actual test execution report](docs/TEST_RESULTS.md). Startup, Flyway migration, and authenticated booking flows have been verified against local MySQL 8.4, with opt-in controller/repository integration tests. Screenshot export and Git author identity remain outstanding; the original AI conversation export was not supplied. See [screenshots/](screenshots/) and [prompts/README.md](prompts/README.md).

## Problem statement

Event booking needs to keep seat availability correct while multiple people book at once, preserve the price paid at the time of purchase, and maintain a reliable booking history. Gather provides authenticated booking and owner-only cancellation around a transactional inventory model, with a responsive web experience for attendees and event administrators.

## Features

- Email/password registration with client-side password confirmation and validation, plus BCrypt hashing; public registration always assigns `USER`.
- JWT access tokens and role-based `ADMIN` endpoints.
- Public upcoming-event discovery, combined name/venue/category/date/price search, selectable sorting, and pagination.
- Admin event creation, editing, deletion protection when booking history exists, and transactional seat additions.
- Ticket booking with event-row pessimistic write locks, booking-time price snapshots, and transactional inventory decrement.
- Owner-only cancellation before event start; booking-row locking and status checks restore inventory once.
- Admin dashboard statistics for total events, bookings by status, tickets sold, available inventory, and confirmed revenue, plus a paginated attendee booking view.
- User-scoped booking history, validation errors, consistent API error payloads, and Swagger UI.
- Responsive React/TypeScript SPA with search and filters, loading and empty states, accessible forms, confirmation dialog, toast feedback, and admin controls.

## Technology stack

| Area | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Web, Spring Security, Spring Data JPA, Hibernate, Bean Validation |
| Authentication | JWT (JJWT), BCrypt |
| Database | MySQL 8, Flyway migrations |
| API docs | springdoc-openapi / Swagger UI |
| Frontend | React, TypeScript, Vite, HTML5, CSS3, Tailwind CSS, React Router DOM |
| UI/API tooling | Axios, React Hook Form, Zod, Lucide React |
| Tests | JUnit 5, Mockito, AssertJ, Spring Boot Test; Vitest, React Testing Library |
| Build | Maven Wrapper, npm |

## Architecture overview

```text
React SPA ── Axios + Bearer JWT ──> Spring MVC controllers
                                      │
                                      ▼
                                Service layer
                               (transactions)
                                      │
                                      ▼
                      Spring Data JPA repositories
                                      │
                                      ▼
                            MySQL 8 + Flyway
```

Controllers validate input and pass DTOs to services. Services enforce business rules and transactions. Repositories persist entities. API responses use DTOs rather than serializing JPA entities. The booking service takes a pessimistic write lock on the event row before checking and decrementing inventory; cancellation locks the booking before changing status and restoring its seats.

## Database schema

Flyway migration `backend/src/main/resources/db/migration/V1__initial_schema.sql` creates `users`, `events`, and `bookings`, including uniqueness, foreign keys, checks, and lookup indexes.

```mermaid
erDiagram
  USERS ||--o{ BOOKINGS : makes
  EVENTS ||--o{ BOOKINGS : receives
  USERS {
    bigint id PK
    varchar full_name
    varchar email UK
    varchar password
    varchar role
    datetime created_at
    datetime updated_at
  }
  EVENTS {
    bigint id PK
    varchar event_code UK
    varchar name
    text description
    varchar venue
    varchar category
    datetime event_date
    decimal ticket_price
    int total_seats
    int available_seats
    varchar image_url
  }
  BOOKINGS {
    bigint id PK
    varchar booking_reference UK
    bigint user_id FK
    bigint event_id FK
    int tickets
    decimal ticket_price_at_booking
    decimal total_price
    datetime booking_date
    varchar status
  }
```

Money is stored as `DECIMAL` and represented in Java as `BigDecimal`. Event and booking times use `LocalDateTime`. Hibernate schema generation is set to `validate`; Flyway owns schema changes.

## API endpoints

Base URL: `http://localhost:8080/api`. Swagger UI: `http://localhost:8080/swagger-ui.html`.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Create a `USER` account |
| POST | `/auth/login` | Public | Authenticate and receive JWT + user |
| GET | `/events` | Public | Page upcoming events |
| GET | `/events/search` | Public | Search upcoming events with combined filters |
| GET | `/events/{id}` | Public | Read event details |
| POST | `/events` | `ADMIN` | Create event |
| PUT | `/events/{id}` | `ADMIN` | Update event while preserving booked-seat count |
| DELETE | `/events/{id}` | `ADMIN` | Delete only when no booking history exists |
| POST | `/events/{id}/add-seats` | `ADMIN` | Increase capacity and available seats |
| POST | `/events/{id}/book` | Authenticated | Book tickets |
| GET | `/bookings/me` | Authenticated | List only the caller's bookings |
| POST | `/bookings/{id}/cancel` | Owner | Cancel before event start and restore seats |
| GET | `/admin/dashboard` | `ADMIN` | Event, ticket, booking-status, and revenue statistics |
| GET | `/admin/events` | `ADMIN` | Paginated event management list, including past events |
| GET | `/admin/bookings` | `ADMIN` | Paginated booking details with attendee name and email |

### Search parameters

`name`, `venue`, `category`, `fromDate`, `toDate`, `minPrice`, and `maxPrice` can be combined. Date values use ISO local date-time, for example `2027-04-18T18:30:00`. Standard Spring pagination is supported with `page`, `size` (maximum 100), and `sort`, for example:

```text
GET /api/events/search?name=jazz&venue=hall&category=Music&minPrice=20&maxPrice=100&page=0&size=12&sort=eventDate,asc
```

All paginated routes use a stable envelope:

```json
{"content":[],"number":0,"size":12,"totalElements":0,"totalPages":0,"first":true,"last":true}
```

### Request examples

Register:

```json
{"fullName":"Rae User","email":"rae@example.com","password":"GoodPass9!"}
```

Create event as an administrator:

```json
{"eventCode":"FRIDAY-JAZZ","name":"Friday Night Jazz","description":"A live set in an intimate room.","venue":"Blue Room","category":"Music","eventDate":"2027-05-14T20:00:00","ticketPrice":42.50,"totalSeats":120,"imageUrl":null}
```

Book tickets with `Authorization: Bearer <JWT>`:

```json
{"tickets":2}
```

Successful registration/login returns `token`, `tokenType`, and safe user details. Booking returns the booking reference, event summary, ticket quantity, price snapshot, total, booking time, and status. Validation errors, missing resources, duplicate data, insufficient seats, and access failures return an error object:

```json
{"timestamp":"2026-01-01T12:00:00Z","status":409,"error":"Conflict","message":"Only 1 tickets are available","path":"/api/events/1/book"}
```

Swagger's **Authorize** action accepts the JWT value (the UI adds the `Bearer` scheme).

The generated OpenAPI spec marks protected operations with `bearerAuth` and leaves registration, login, and event discovery public. It documents request examples, success and error response schemas, and route-specific HTTP statuses. Common statuses are `201` for registration, `400` for invalid input, `401` for missing/invalid authentication, `403` for role or ownership denial, `404` for missing records, and `409` for duplicate or booking conflicts. Errors use the `ApiError` fields shown above.

## Authentication and authorization

Passwords are BCrypt-encoded and never returned. Registration cannot set a role. Use the optional `ADMIN_EMAIL` and `ADMIN_PASSWORD` environment variables to bootstrap the first administrator at startup; the password must be at least 16 characters. The bootstrap creates an account only when that email does not already exist. Do not place these values in source control. Authenticated requests send `Authorization: Bearer <token>`. Configure `JWT_SECRET` to a strong random value of at least 32 bytes and set a suitable `JWT_EXPIRATION` in milliseconds. `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` are required; the application has no fallback database credentials or JWT key and fails to start if they are missing.

## Business rules

- Event codes and account emails are unique; duplicate conflicts return HTTP 409.
- Only future events are listed and booked; event prices must be positive and capacities at least one.
- A booking quantity must be a positive integer and cannot exceed the locked row's current inventory.
- Booking total uses the event's price at booking time and is stored on the booking.
- An administrator cannot reduce event capacity below the number of already booked tickets.
- Events with any booking history cannot be deleted.
- Only a booking owner may cancel, and only before event start. A second cancellation is rejected.
- Booking and cancellation run in transactions. Event write locks serialize inventory mutations, preventing overselling; cancellation locks the booking so inventory restoration happens once.

## Prerequisites

- JDK 21 (the Maven Wrapper downloads Maven; Maven does not need to be installed globally).
- Node.js 20.19+ and npm (Vite's current major requires a modern Node release).
- MySQL Server 8.x running locally.
- Git.

Docker and Docker Compose are not used or required.

## MySQL setup

Start the local MySQL 8 server, then connect as an administrative user and create the application database and least-privilege account:

```sql
CREATE DATABASE event_booking CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'event_app'@'localhost' IDENTIFIED BY 'choose-a-strong-local-password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON event_booking.* TO 'event_app'@'localhost';
FLUSH PRIVILEGES;
```

Flyway applies the schema automatically at backend startup. No in-memory database is configured.

The opt-in MySQL integration tests use a separate schema and database account so they never clear the normal application database:

```sql
CREATE DATABASE event_booking_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'event_app_test'@'localhost' IDENTIFIED BY 'choose-a-separate-test-password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON event_booking_test.* TO 'event_app_test'@'localhost';
FLUSH PRIVILEGES;
```

## Backend setup

```bash
cd backend
cp .env.example .env
# Edit .env with your local MySQL credentials and a new JWT_SECRET.
set -a
source .env
set +a
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`. To create the first admin, set `ADMIN_EMAIL`, `ADMIN_PASSWORD` (16+ characters), and optionally `ADMIN_FULL_NAME` in `.env` before startup. Remove the bootstrap variables after the account is created.

## Frontend setup

In a separate terminal:

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

The SPA runs at `http://localhost:5173`. `VITE_API_BASE_URL` defaults to `http://localhost:8080/api`. For production, build with `npm run build` and serve `frontend/dist` from a static web server configured to route SPA paths to `index.html`.

## Tests and coverage

Run backend tests and generate JaCoCo output:

```bash
cd backend
./mvnw test
# Report: target/site/jacoco/index.html

# Optional real-MySQL controller/repository and concurrency integration tests.
# Configure these variables with the dedicated event_booking_test account first.
MYSQL_TEST_DB_USERNAME=event_app_test MYSQL_TEST_DB_PASSWORD='your-test-password' \
  ./mvnw -Dmysql.integration=true test
```

Run frontend tests:

```bash
cd frontend
npm test
npm run test:coverage
# Coverage output: coverage/index.html
```

Actual commands, pass/fail counts, measured coverage, and environment limitations are recorded in [docs/TEST_RESULTS.md](docs/TEST_RESULTS.md). With the MySQL integration suite, backend service line coverage is 96.83% (61/63 lines) and measured backend line coverage is 90.70% (156/172). Frontend coverage for files exercised/imported by the current suite is 85.09% lines, 74.52% statements, 77.06% branches, and 68.25% functions; it is not whole-application coverage.

## Screenshots

No screenshot file is included yet. The frontend was opened and visually inspected in a browser, but exporting that browser capture to the repository was blocked by the browser's safety policy. No placeholder or reconstructed image is presented as an application screenshot. See [`docs/TEST_RESULTS.md`](docs/TEST_RESULTS.md).

## Git workflow and history

This is a fresh Git repository for the assessment. It is initialized but currently has no commits because no verified Git author identity was configured. The task prohibits invented identities; once a Git author name and verified email are provided, create meaningful commits for completed work and inspect them with `git log --oneline --decorate`. No prior assessment history was imported. Codex co-author trailers are omitted because a verified co-author email was not available in the authoring environment.

## My AI Usage

OpenAI Codex assisted with architecture, scaffolding, backend and frontend implementation, tests, debugging, and documentation. The generated code and design choices were reviewed during implementation, and recorded tests/builds are listed in `docs/TEST_RESULTS.md`. AI-generated code can contain defects and needs human review; the developer remains responsible for security, requirements, and final validation. The original conversation export has not been supplied or preserved, so full AI-history compliance is not claimed. Place the original export in `prompts/` when it becomes available, following [prompts/README.md](prompts/README.md).

## Known limitations

- Payment processing, refunds, email delivery, and external calendar sync are not included; bookings are local confirmations.
- Image URLs are optional external references; no upload or image-hosting service is included.
- LocalDateTime values use the configured application/database timezone and do not carry a timezone offset.
- Production deployment requires infrastructure outside this repository. The opt-in MySQL integration suite uses a separate `event_booking_test` schema.
- Flyway applied the migration successfully on MySQL 8.4, but logs an upgrade recommendation because its bundled tested-version range ends before 8.4.
- Screenshot export was blocked by the browser safety policy, so the repository does not yet contain actual application screenshots.
- Git author identity was not configured, so the fresh repository has no commits yet.
- The original AI conversation export remains pending.

## Future improvements

- Add payment-provider integration and a durable refund workflow.
- Expand MySQL integration coverage to additional administrator and filter combinations; the current opt-in suite covers core auth, event, booking, authorization, and concurrency paths.
- Add email confirmations, organizer reporting, and richer event image management.
- Add refresh tokens, rate limiting, and audit events for administrative actions.
