# Test execution results

Results recorded on 2026-12-12 from commands run in this repository. Backend verification used OpenJDK 21.0.13 and local MySQL Community Server 8.4.13. The test database was a dedicated `event_booking_test` schema.

## Backend unit suite

Command: `cd backend && ./mvnw test`

- **PASS:** 25 unit tests; 0 failures, 0 errors. The 5 opt-in MySQL integration tests are skipped unless explicitly enabled.
- Groups: `AuthServiceTest` (4), `BookingServiceTest` (7), `EventServiceTest` (13), and `EventSeatInvariantTest` (1).
- JDK 21.0.13 compiled and ran the Java 21 target.

## MySQL integration suite

Command: `cd backend && ./mvnw -Dmysql.integration=true test`, with `MYSQL_TEST_DB_USERNAME` and `MYSQL_TEST_DB_PASSWORD` set for the dedicated test account.

- **PASS:** 30 tests; 0 failures, 0 errors, 0 skipped (25 unit tests plus 5 integration tests).
- Flyway validated and applied `V1__initial_schema.sql` to the empty MySQL 8.4 test schema. Hibernate validated the migrated schema.
- Integration tests exercised HTTP registration and role assignment, JWT authentication, admin authorization, event creation and search, booking price and inventory persistence, rejection of fractional ticket/seat quantities without inventory mutation, owner-only cancellation, concurrent booking limits, concurrent duplicate cancellation, admin dashboard/event/booking endpoints, stable pagination envelopes, and generated OpenAPI security/examples/error schemas.
- Admin integration checks verified event, booking, ticket, and revenue statistics; paginated management of all events (including past events); attendee name/email in the global booking view; and `403 Forbidden` for non-admin access.
- A separate live API smoke run against the application database also passed: admin bootstrap/login, unauthenticated access denial, attendee registration/login, event create/search/sorting/update/add seats, booking history and totals, cross-user cancellation denial, cancellation and seat restoration, event deletion protection, and deletion of unused events.
- The live concurrency run sent 12 simultaneous one-ticket booking requests for 3 seats: 3 succeeded, 9 were rejected, and inventory never became negative. Two concurrent cancellation requests produced one success and one conflict; the seat was restored once.
- JaCoCo with the full unit and MySQL integration suite: service line coverage **61/63 (96.83%)**; measured backend line coverage **156/172 (90.70%)**.
- After removing fallback database credentials and the fallback JWT key, the integration suite still passed. A separate startup check with `JWT_SECRET` removed failed fast with the missing-property error; the normal app then started from the ignored local `.env` file. Jackson was configured to reject decimal JSON values for integer quantities, and malformed request bodies return the shared 400 error envelope. The default unit command also passed without exporting database credentials or a JWT key.
- Flyway emitted an upgrade recommendation because MySQL 8.4 is newer than the latest MySQL version its bundled support check says it has tested (8.1). The migration and application flows passed on 8.4.13.

The integration suite is gated so the normal `./mvnw test` command does not require or modify a database. It always targets the dedicated `event_booking_test` schema, never the application schema.

## Frontend

Commands run from `frontend/`:

```bash
npm test
npm run build
npm run test:coverage
npm audit
```

- Unit and component tests: **PASS**, 28 tests across 9 files, including login and registration validation (including password confirmation), registration success/error handling, event search, filtering and sorting, booking and cancellation, sold-out state, admin route protection, dashboard statistics, paginated event and attendee-booking lists, event editing/deletion/seat additions, and admin API error/empty states.
- Production TypeScript/Vite build: **PASS**.
- `npm audit`: **PASS**, 0 vulnerabilities.
- Vitest V8 coverage for files exercised/imported by the test suite: statements **74.52% (272/365)**, branches **77.06% (205/266)**, functions **68.25% (86/126)**, lines **85.09% (177/208)**. This is the measured suite scope, not a claim that every source file is covered.
- The Vite development server was started and the landing page was visually inspected in a browser. The API-unavailable state was visible before MySQL/backend startup; the full backend workflows were then verified with the live MySQL API checks above.

## Application startup and API documentation

- Started MySQL locally and confirmed `mysqld is alive`.
- Started Spring Boot with the documented environment configuration on Java 21.0.13. It connected to MySQL 8.4.13, applied Flyway migration V1 to the clean application schema, passed Hibernate schema validation, bootstrapped the optional administrator, and started on port 8080.
- `GET /v3/api-docs` returned successfully on the restarted normal app runtime. The live spec was checked for bearer security on protected routes, public registration/login/discovery routes, request and error examples, the `ApiError` schema, and route-specific status codes. Admin login and dashboard plus all paginated list responses were also checked against the application database; list responses use the stable page envelope and no longer emit Spring's `PageImpl` serialization warning.
- A live request with fractional `tickets` and `seats` values returned `400` for both fields, left event inventory unchanged, and allowed deletion of the unused verification event.
- The frontend production build and Vite development server were both verified.

## Screenshots and remaining repository items

The frontend was visually inspected in a browser, but no screenshot file is included. Exporting the captured browser screenshot into this repository was blocked by the browser safety policy. No placeholder or reconstructed image is presented as an application screenshot; see [`screenshots/README.md`](../screenshots/README.md).

Git is initialized, but there are no commits because no verified author name and email are configured. The task prohibits inventing identities. Codex co-author trailers are omitted because no verified Codex co-author email is available.

The supplied files did not include the original Codex conversation export. The `prompts/` directory explains where to place it; no conversation history was reconstructed.
