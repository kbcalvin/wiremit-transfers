
# Wiremit Transfers Service

A RESTful money transfer service developed for the Wiremit Graduate Trainee (Engineering) take-home practical.

## Project Overview

The application allows customers to create, retrieve and cancel money transfers to their registered recipients. It implements accurate financial calculations, database constraints, input validation, exception handling and automated testing.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend application framework |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL 17 | Relational database |
| Maven | Dependency management and build automation |
| Jakarta Validation | Request validation |
| JUnit | Automated testing |
| Mockito and MockMvc | Mocking and controller testing |
| Docker | Application containerisation |
| Docker Compose | Multi-container orchestration |
| GitHub Actions | Continuous integration |

## Business Rules

- All transfers are denominated in USD.
- Minimum transfer amount: USD 10.00.
- Maximum transfer amount: USD 1,000.00.
- Transfer fee: 3% of the transfer amount.
- Minimum transfer fee: USD 2.00.
- Total payable equals the transfer amount plus the fee.
- Recipients must belong to the specified customer.
- New transfers are created with PENDING status.
- Only PENDING transfers can be cancelled.
- Financial values are rounded to two decimal places using HALF_UP rounding.

### Fee Calculation Examples

| Amount (USD) | Fee (USD) | Total (USD) |
|---:|---:|---:|
| 10.00 | 2.00 | 12.00 |
| 50.00 | 2.00 | 52.00 |
| 66.67 | 2.00 | 68.67 |
| 100.00 | 3.00 | 103.00 |
| 1000.00 | 30.00 | 1030.00 |

## Application Architecture

The application follows a layered architecture:

```text
HTTP Client
    |
Controller
    |
Service
    |
Repository
    |
PostgreSQL Database
```

- Controllers handle HTTP requests and responses.
- Services implement business logic.
- Repositories provide database access.
- Entities represent database tables.
- DTOs define request and response structures.
- Global exception handling provides consistent API errors.

## Database Design

The database contains three related tables:

- customers
- recipients
- transfers

A customer can have multiple recipients and transfers. Each recipient belongs to one customer.

Primary keys, foreign keys, unique constraints and check constraints protect database integrity. A composite foreign key prevents transfers from referencing recipients belonging to another customer.

The schema.sql file creates the tables and loads sample data consisting of three customers, four recipients and eleven transfers.

All sample records are demonstration data.

## Getting Started

### Prerequisites

- Git
- Docker with Docker Compose
- Java 21 JDK for running tests outside Docker

### 1. Configure Environment Variables

From the project root, create a local environment file.

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Linux or macOS:

```bash
cp .env.example .env
```

Replace the placeholder password in .env with a password for the local demonstration database.

The .env file is excluded from Git.

### 2. Start the Application

```bash
docker compose up --build -d
```

Docker Compose builds the API image, starts PostgreSQL, automatically creates the database tables, loads sample data and starts the application after PostgreSQL becomes healthy.

Database initialisation occurs when the PostgreSQL volume is first created.

### 3. Verify the Application

```bash
docker compose ps
```

The API is available at:

http://localhost:8080

Test the health endpoint:

```bash
curl http://localhost:8080/health
```

Expected response:

```json
{
  "status": "ok"
}
```

On Windows PowerShell, use curl.exe instead of curl.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /health | Check application and database health |
| POST | /transfers | Create a new transfer |
| GET | /transfers/{id} | Retrieve a specific transfer |
| PATCH | /transfers/{id}/cancel | Cancel a pending transfer |
| GET | /customers/{id}/transfers | Retrieve customer transfer history |

### Create a Transfer

Request:

POST /transfers

Content-Type: application/json

```json
{
  "customerId": 1,
  "recipientId": 2,
  "amount": 250.00
}
```

Example response:

HTTP 201 Created

```json
{
  "id": 12,
  "customerId": 1,
  "recipientId": 2,
  "amount": 250.00,
  "fee": 7.50,
  "total": 257.50,
  "status": "PENDING",
  "createdAt": "2026-12-10T10:06:20Z"
}
```

The transfer ID and timestamp vary depending on the database state.

### Invalid Transfer

```json
{
  "customerId": 1,
  "recipientId": 2,
  "amount": 5.00
}
```

Expected status: HTTP 400 Bad Request.

### Retrieve a Transfer

```bash
curl http://localhost:8080/transfers/12
```

Use the ID returned when creating the transfer.

### Cancel a Transfer

```bash
curl -X PATCH http://localhost:8080/transfers/12/cancel
```

Only pending transfers can be cancelled. Attempting to cancel a non-pending transfer returns HTTP 409 Conflict.

### Retrieve Customer Transfers

```bash
curl http://localhost:8080/customers/1/transfers
```

### Filter by Status

```bash
curl "http://localhost:8080/customers/1/transfers?status=PENDING"
```

Transfers are returned in newest-first order.

## HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful operation |
| 201 | Transfer successfully created |
| 400 | Invalid request |
| 404 | Resource not found |
| 409 | Transfer status conflict |
| 503 | Database unavailable |

## SQL Queries

The queries.sql file contains the three required reporting queries:

1. Pending transfers older than one hour, including customer and recipient names.
2. Total transfer amounts and fees per customer for the current month, ordered by total amount descending.
3. Customers who have never sent a transfer.

To execute the queries with the default Docker database settings:

Windows PowerShell:

```powershell
Get-Content -Raw queries.sql | docker compose exec -T db psql -U wiremit_user -d wiremit_db
```

Linux or macOS:

```bash
docker compose exec -T db psql -U wiremit_user -d wiremit_db < queries.sql
```

## Automated Testing

The test suite contains tests for:

- Fee calculation and monetary rounding.
- Transfer amount boundaries.
- Invalid financial inputs.
- Health endpoint responses.
- Transfer endpoint operations and validation.
- Customer transfer history and filtering.
- Spring Boot application context startup.

### Running Tests Locally

A PostgreSQL database with schema.sql already applied is required for the complete test suite.

Configure the DB_URL, DB_USERNAME and DB_PASSWORD environment variables before running the tests.

Windows PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/wiremit_db"
$env:DB_USERNAME = "postgres"

$credential = Get-Credential -UserName "postgres"
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password

.\mvnw.cmd clean test
```

Linux or macOS:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/wiremit_db
export DB_USERNAME=postgres

read -s -p "Database password: " DB_PASSWORD
export DB_PASSWORD
echo

chmod +x mvnw
./mvnw clean test
```

Adjust the connection settings for your own local PostgreSQL installation.

Never commit actual database credentials.

## Continuous Integration

GitHub Actions is configured to run the Maven build and automated test suite on every push and pull request.

The workflow provisions a temporary PostgreSQL database, initialises the schema, configures Java 21 and executes the Maven verify lifecycle.

Workflow configuration:

.github/workflows/ci.yml

## Docker Data Persistence

PostgreSQL data is stored in a named Docker volume.

Stop and remove the containers:

```bash
docker compose down
```

Restart the application:

```bash
docker compose up -d
```

Database records are retained between container recreations.

To completely reset the demonstration database:

```bash
docker compose down -v
docker compose up --build -d
```

Warning: The reset command permanently deletes the existing Docker database volume and its records.

## Engineering Decisions

### Financial Accuracy

BigDecimal is used instead of floating-point data types to avoid precision errors in monetary calculations.

### Database Integrity

Database constraints complement application validation to protect the consistency of stored records.

### Transaction Management

Transactional service methods ensure that database operations are executed consistently.

Pessimistic locking is used during cancellation to prevent concurrent requests from independently modifying the same pending transfer.

### Separation of Responsibilities

Controllers, services and repositories are separated to improve maintainability and testability.

### Containerisation

A multi-stage Dockerfile separates application compilation from runtime execution. The runtime container uses an unprivileged user.

### Configuration and Security

Database connection settings are supplied through environment variables rather than hardcoded credentials.

## Assumptions

- All monetary transactions use USD.
- Transfer amounts must not contain fractional cents.
- Monthly reporting includes transfers of all statuses.
- Customer and recipient management are outside the scope of this practical.
- The service records transfers but does not execute actual financial payments.
- The demonstration API is intended for local use and does not implement authentication or authorisation.

## Areas of Focus

My primary focus was backend software engineering, particularly financial accuracy, database integrity, REST API design, input validation and automated testing.

I also implemented containerisation and continuous integration to improve portability and reproducibility.

I chose these areas because I am interested in developing reliable, maintainable backend applications using Java and Spring Boot.

## Future Improvements

With additional development time, I would introduce:

- Authentication and role-based authorisation.
- Transfer idempotency to prevent duplicate transactions.
- More database-backed integration tests.
- Concurrent request and performance testing.
- Database migration management using Flyway.
- OpenAPI documentation.
- Structured logging and operational monitoring.
- Production-grade secrets management.
- Integration with payment processing systems.

## Author

Kudakwashe Calvin Bamusi

BSc Information Technology

Graduate Trainee (Engineering) Applicant

GitHub: https://github.com/kbcalvin
