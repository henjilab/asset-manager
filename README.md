# Asset Manager API

[![CI](https://github.com/henjilab/asset-manager/actions/workflows/ci.yml/badge.svg)](https://github.com/henjilab/asset-manager/actions/workflows/ci.yml)

> **Resumo em português:** API REST para cadastro e controle de ativos de TI, construída como projeto de estudo de Java + Spring Boot por um técnico de suporte de campo em transição para backend. Inclui autenticação JWT, PostgreSQL com migrations Flyway, mensageria com RabbitMQ publicada só após o commit, auditoria e histórico completo de alterações, 19 testes automatizados com Testcontainers e CI no GitHub Actions. O restante deste README está em inglês.

A REST API for registering and tracking IT assets (notebooks, monitors, peripherals), built as a **Java + Spring Boot** learning project by an IT field support technician transitioning into backend development.

## Tech stack

- Java 25
- Spring Boot 4.2.1 (Spring Web, Spring Data JPA, Bean Validation)
- Spring Security with JWT authentication (OAuth2 Resource Server)
- PostgreSQL 17 via Docker Compose
- Flyway (versioned schema migrations)
- RabbitMQ (asynchronous messaging with Spring AMQP)
- Swagger/OpenAPI (springdoc)
- JUnit 5, Mockito and MockMvc (service and controller tests)
- GitHub Actions (CI running the test suite on every push and pull request)
- Testcontainers (real, disposable PostgreSQL 17 in tests)
- Lombok
- Maven

## Architecture

The project follows a layered architecture, each layer with a single responsibility:

- `controller` — receives HTTP requests and returns JSON responses. It only knows the DTOs.
- `service` — holds the business rules and the conversion between DTOs and the entity.
- `repository` — talks to the database (Spring Data JPA, no hand-written SQL).
- `dto` — the API contract: `AssetRequest` (create input), `AssetUpdateRequest` (partial update input), `AssetResponse` (output), `AssetHistoryResponse` (history output), `LoginRequest` and `LoginResponse`. The entity is never exposed directly.
- `config` — Spring Security setup, JWT issuing/validation, messaging (RabbitMQ exchange, queue and binding) and auditing (who the logged-in user is).
- `messaging` — the `AssetCreatedEvent`, the publisher that sends it to RabbitMQ after the transaction commits, and the consumer that logs the asset-created notification.
- `exception` — custom exceptions and global error handling.
- `domain` — JPA entities: `Asset` (assets table) and `AssetHistory` (change history table).

## Endpoints

| Method | Route | Description |
|--------|-------|-------------|
| POST | `/auth/login` | Authenticates and returns a JWT |
| POST | `/assets` | Registers a new asset |
| GET | `/assets` | Lists assets with pagination and filters |
| GET | `/assets/{id}` | Fetches an asset by id |
| PATCH | `/assets/{id}` | Partially updates an asset |
| DELETE | `/assets/{id}` | Deletes an asset |
| GET | `/assets/{id}/history` | Paginated change history for the asset |

PATCH is partial: only the fields sent in the JSON are changed, the rest keep their original values. A field sent blank is rejected with **400** — absence means "do not change", blank does not erase a required field. Creation responds **201 Created** and deletion **204 No Content**.

### Pagination and filters

Listing is paginated and accepts optional filters by category and location:

```http
GET /assets?page=0&size=10&sort=id,asc
GET /assets?category=Notebook
GET /assets?location=TI&page=0&size=2
```

- `page` starts at 0, the default size is 10, and the ceiling is 100 per page.
- The `category` and `location` filters are optional, combinable and case-insensitive.
- The response carries the items in `content` and the totals in `page` (`totalElements` and `totalPages`), reflecting the applied filter.
- A filter with no results returns an empty page with status 200.

## Authentication

The API is stateless and uses JWT. Log in at `POST /auth/login` and send the returned token on the other requests:

```http
Authorization: Bearer <token>
```

Without a valid token, the asset endpoints return **401 Unauthorized**. Invalid credentials at login also return **401**, with the generic message `Invalid username or password`. The token expires after 30 minutes.

Credentials and the signing secret come from environment variables (`APP_USERNAME`, `APP_PASSWORD` and `JWT_SECRET`) with no default value: without them, the application refuses to start. For local development, the `local` profile (`application-local.properties`) provides example values — never use those values outside your own machine.

## Validation and errors

- Create fields are required (`@NotBlank`), except `notes`, an optional remark about the asset capped at 1000 characters (`@Size`). Text fields are capped at 255 characters, mirroring the database columns, so invalid input is rejected by validation naming the field — instead of blowing up in the database.
- The `assetTag` (asset number) must be exactly 6 digits. The rule is enforced in three layers: DTO validation, `length = 6` on the entity, and a unique `varchar(6)` column in the database.
- Invalid data returns **400** with a field → error message map.
- A nonexistent id returns **404** with a clear message: `{"error": "Asset not found: id 99"}`.
- A duplicate `assetTag` returns **409 Conflict** — uniqueness is guaranteed by a database constraint and handled by the API. Any other integrity violation returns **400** with the generic message `Invalid data`, without inventing a cause the API does not know.

## Database and migrations

The schema is versioned with Flyway: every database change is a numbered migration in `src/main/resources/db/migration`, applied automatically when the application starts. Hibernate runs with `ddl-auto=validate` — it only checks that the entity matches the table, creating or altering nothing.

- `V1__create_asset_table.sql` — creates the sequence and the assets table.
- `V2__add_notes_to_asset.sql` — adds the remarks column (`notes`).
- `V3__add_audit_columns_to_asset.sql` — adds the audit columns (`created_at`, `created_by`, `updated_at`, `updated_by`).
- `V4__create_asset_history_table.sql` — creates the change history table, indexed by asset.
- `V5__change_asset_history_values_to_text.sql` — widens the history value columns to `text`, so the full asset snapshot fits even with long remarks.

An applied migration is never edited; fixes and evolution ship as a new version.

## Auditing and history

Each asset carries who created it and who last changed it, and when: `createdAt`, `createdBy`, `updatedAt` and `updatedBy`, filled automatically by Spring Data JPA from the JWT user. Creation fields are never overwritten.

On top of that, every change is recorded in a history table, one row per changed field, with the old value, the new value, who changed it and when. Creating and deleting an asset also generate a record, with a full JSON snapshot of the asset — you can see how it was born and how it looked when it was removed.

History is queried at `GET /assets/{id}/history`, paginated, newest first. It survives asset deletion: a deleted asset keeps a queryable history. The endpoint only returns **404** when neither an asset nor history exists for the given id; a page beyond the end returns an empty list with the pagination totals.

## Messaging

When an asset is registered, the API publishes an `asset.created` event to RabbitMQ (topic exchange `asset.events`, durable queue `asset.created.notifications`). A consumer inside the application receives the event and logs the notification.

The service does not talk to RabbitMQ directly: it announces a domain event inside the transaction, and a transactional listener (`@TransactionalEventListener`, `AFTER_COMMIT` phase) only forwards the event to the broker after the transaction commits to the database. If the registration rolls back, no notification is published — nobody is told about an asset that was never born. The remaining window (the application crashing between commit and publish) is what the outbox pattern, in the next steps, will close.

Publishing is asynchronous: if the consumer is down, the message waits in the queue and is delivered when it returns, without blocking registration. The RabbitMQ management UI is at `http://localhost:15672` (user and password `guest` in local development).

## Decisions and what broke

Things that went wrong while building this, and what changed because of them:

- **History values overflowed their column.** The history stored old/new values in `varchar(255)`, but a full asset snapshot with long remarks does not fit. The fix was a new Flyway migration (V5) widening the columns to `text` — and the lesson that a column size is a design decision, not a default.
- **An error message lied.** The generic integrity-violation handler returned status 400 with a message copied from the duplicate-assetTag branch, telling users the asset tag already existed when something else had failed. It now returns a generic `Invalid data`, and field size limits mirror the database columns so validation rejects bad input naming the field, instead of the database rejecting it anonymously.
- **Events could announce a rollback.** The service originally published to RabbitMQ inside the transaction: if the database rolled back afterwards, a notification about a nonexistent asset had already left. The service now announces a domain event and a transactional listener forwards it only after commit. The remaining gap — crashing between commit and publish — is exactly what the outbox pattern solves, and it is next on the list.
- **Secrets had defaults.** Username, password and JWT secret shipped with fallback values, so the API would happily start anywhere with example credentials. They now come from environment variables with no default: without them the application refuses to start (fail closed). Example values live only behind an explicit `local` profile.
- **CI failed on a permission bit.** The first GitHub Actions run went red because `mvnw` was not executable in the repository — invisible on Windows, fatal on Linux. Fixed by setting the executable bit in Git; the pipeline has been green since.
- **Tests ran on a different database than production.** The suite used H2 while the application used PostgreSQL, so green tests proved less than they seemed. Tests now run against a real PostgreSQL 17 via Testcontainers, applying the Flyway migrations from scratch — including an integration test that creates, updates, deletes and then reads the history of an asset end to end.

## Running it

Prerequisites: JDK 25 and Docker. The project uses the Maven Wrapper, so Maven does not need to be installed separately.

Start PostgreSQL and RabbitMQ (ports bound to `127.0.0.1`, reachable only from your own machine):

```bash
docker compose up -d
```

Start the API with the local development profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

On Windows PowerShell, use `.\mvnw.cmd` instead of `./mvnw` and quote the argument: `"-Dspring-boot.run.profiles=local"`. Without the `local` profile, set the `APP_USERNAME`, `APP_PASSWORD` and `JWT_SECRET` variables — without them the application will not start, on purpose.

The API runs at `http://localhost:8080` and the interactive documentation at `http://localhost:8080/swagger-ui.html`.

### Tests

```bash
./mvnw test
```

There are 19 automated tests: service, controllers, JWT authentication, input validation, error handling, context loading and one full-flow integration test. Tests that touch the database start a real, disposable PostgreSQL 17 via Testcontainers and apply the Flyway migrations from scratch, proving the schema comes up on the same database the application uses — Docker must be running. The integration test registers an asset with remarks at the limit, changes one field, deletes the asset and checks the history from newest to oldest. The same suite runs in CI (GitHub Actions) on every push and pull request — the badge at the top of this README shows the latest run.

## Usage example

Log in:

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "field.tech",
  "password": "field-password"
}
```

Register an asset with the returned token:

```http
POST http://localhost:8080/assets
Authorization: Bearer <token>
Content-Type: application/json

{
  "assetTag": "077990",
  "category": "Notebook",
  "brand": "Dell",
  "model": "Pro 16",
  "location": "TI",
  "owner": "marcos.rsantos",
  "notes": "Screen has a small scratch"
}
```

List notebooks, paginated:

```http
GET http://localhost:8080/assets?category=Notebook&page=0&size=10
Authorization: Bearer <token>
```

Update only the location of asset 1:

```http
PATCH http://localhost:8080/assets/1
Authorization: Bearer <token>
Content-Type: application/json

{
  "location": "Suporte"
}
```

## Next steps

- [x] Error handling (404 for asset not found)
- [x] Input validation (Bean Validation)
- [x] Service layer
- [x] Input and output DTOs
- [x] PostgreSQL instead of H2
- [x] Swagger/OpenAPI documentation
- [x] Service unit tests (JUnit/Mockito)
- [x] Controller tests (MockMvc)
- [x] Authentication with Spring Security and JWT
- [x] Pagination and filters on asset listing
- [x] Versioned migrations with Flyway
- [x] Messaging with RabbitMQ
- [x] Audit fields (who created/changed it and when)
- [x] Full change history per asset
- [x] CI with GitHub Actions running the tests
- [x] Integration tests with Testcontainers (real PostgreSQL)
- [x] Event publishing only after transaction commit
- [ ] Angular front-end consuming the API
- [ ] Outbox pattern for event publishing
- [ ] `publicId` UUIDv7 exposed in the API
