# Card Management & Transaction Service

Mini Spring Boot backend for cardholder/card/transaction management with pagination, transactional DB operations, request-response logging, and nested third-party BIN lookup.

## Tech Stack

- Java 21
- Spring Boot 3.3.x
- Spring Web + WebFlux (`WebClient`)
- Spring Data JPA + Validation
- MSSQL JDBC driver
- H2 (tests)
- Lombok
- Springdoc OpenAPI

## Project Structure

- `controller/`: REST APIs
- `dto/`: request/response models
- `service/`: business logic + `@Transactional`
- `repository/`: JPA repositories
- `entity/`: JPA entities
- `config/`: filter + WebClient config
- `exception/`: global exception handling
- `client/`: third-party API client wrapper
- `util/`: PAN/sensitive-data helpers

## Database

Target DB name: `TESTDB` (MSSQL)

Default `application.yml`:

- URL: `jdbc:sqlserver://localhost:1433;databaseName=TESTDB;encrypt=true;trustServerCertificate=true`
- Username: `${DB_USERNAME:cardapp_user}`
- Password: `${DB_PASSWORD:ChangeMeCardApp123!}`

JPA mode is `ddl-auto=update` for quick setup.

Plain SQL script (no Flyway required):

- `sql/testdb-init.sql`

SSMS setup (one-time):

1. Open SSMS and connect to your SQL Server instance.
2. Open `sql/testdb-init.sql`.
3. Execute the script (`F5`).
4. Verify tables under `TESTDB > Tables`: `cardholder`, `card`, `transaction`.

Note: the script recreates these tables (drops existing data in them).

Optional seed data (manual):

- Script: `sql/testdb-seed.sql`
- Purpose: inserts demo cardholders, cards, and transactions for quick API testing.
- Run this only when you want sample data; it clears existing records in these tables first.

SQL login setup done for local development:

- SQL Login: `cardapp_user`
- Default password: `ChangeMeCardApp123!` (change this in your local SQL Server)

## Run

```bash
./gradlew bootRun
```

Windows:

```powershell
.\gradlew.bat bootRun
```

## API Endpoints

### Cardholder (CRUD)

- `POST /api/v1/cardholders`
- `GET /api/v1/cardholders/{id}`
- `PUT /api/v1/cardholders/{id}`
- `DELETE /api/v1/cardholders/{id}`

### Cards (CRUD)

- `POST /api/v1/cards`
- `GET /api/v1/cards/{id}`
- `PUT /api/v1/cards/{id}`
- `DELETE /api/v1/cards/{id}`
- `PUT /api/v1/cards/{id}/status`
- `GET /api/v1/cards?page=0&size=10` (size is always forced to 10)
- `GET /api/v1/cards/{id}/bin-info`

### Transactions

- `POST /api/v1/transactions`
- `GET /api/v1/transactions?cardId=...&page=0&size=10` (size is always forced to 10)

## Third-Party Nested Call (API Ninjas Free Tier)

`GET /api/v1/cards/{id}/bin-info`:

1. Reads local card + BIN.
2. Calls API Ninjas BIN API (`GET /v1/bin?bin=...`).
3. Returns merged payload.

Config keys:

- `external.bin-lookup.base-url` (default `https://api.api-ninjas.com`)
- `external.bin-lookup.endpoint` (default `/v1/bin`)
- `external.bin-lookup.api-key` (or env `API_NINJAS_API_KEY`)
- `external.bin-lookup.timeout-ms`

## Logging

- Request/response logging filter: `RequestResponseLoggingFilter`
- Sensitive fields are masked before logging
- File output configured in `src/main/resources/logback-spring.xml`
- Default log file: `logs/cardmanagement.log`

## Swagger / OpenAPI

- API docs: `http://localhost:8080/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Postman

Import:

- `postman/Maybank-GTD-Cards-Assignment.postman_collection.json`

Set collection variables:

- `baseUrl` (default `http://localhost:8080`)
- `apiNinjasApiKey` (free key)

## Tests

Run:

```bash
./gradlew test
```

Service-layer unit tests are in `src/test/java/com/example/cardmanagement/service`.
