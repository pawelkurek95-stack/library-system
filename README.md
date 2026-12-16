# Library Management System

A Java backend application for managing a library catalogue, user accounts and book lending. Built with Spring Boot, Spring Data JPA and PostgreSQL, the application focuses on REST API design, data integrity, concurrent operations, security and automated integration testing.

The project evolved from a console-based JDBC application into a layered Spring Boot REST API. The original implementation is retained as a reference.

> **Development status:** The catalogue, lending workflow, user registration, password hashing and foundational API security are implemented. JWT authentication, role-based authorization and account ownership checks are planned. Protected endpoints are exercised through mock authentication in integration tests.

## Technology Stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Application and business logic |
| Spring Boot 3.5.4 / Spring MVC | Application configuration and REST API |
| Spring Data JPA / Hibernate | Persistence, entity mapping and transaction management |
| Spring Security | Endpoint access rules and BCrypt password hashing |
| Jakarta Bean Validation | Request validation |
| PostgreSQL | Relational database and integrity constraints |
| Maven | Dependency management and build automation |
| JUnit 5 / MockMvc / Spring Security Test | Automated unit and integration testing |

## Key Features

- REST API for book and user management, including borrowing and returning books.
- Layered architecture with constructor-based dependency injection and request/response DTOs.
- PostgreSQL persistence with foreign keys, unique email constraints and a native book-status enum.
- Service-layer business rules, transaction management and Hibernate dirty checking.
- Optimistic locking to detect conflicting concurrent book updates.
- Email normalization and duplicate registration handling at application and database levels.
- BCrypt password hashing, input validation and stateless Spring Security configuration.
- Centralized exception handling with consistent HTTP error responses.
- Automated integration tests against a dedicated PostgreSQL database, including multithreaded concurrency tests.

## Architecture

```text
HTTP Client
    |
    v
Spring Security Filter Chain
    |
    v
REST Controllers / Request and Response DTOs
    |
    v
Service Layer (business logic and transactions)
    |
    v
Spring Data JPA Repositories
    |
    v
Hibernate / JDBC
    |
    v
PostgreSQL
```

Controllers handle HTTP requests, validate incoming DTOs and delegate business operations to services. Services enforce lending rules, manage transactions and coordinate persistence. Repository interfaces provide database access through Spring Data JPA, while Hibernate manages entity mapping and changes to persistent objects.

Response DTOs separate API contracts from persistence entities. For example, public catalogue responses do not expose borrower information, and user registration responses do not expose passwords or password hashes.

A centralized exception handler translates application, validation and selected persistence exceptions into appropriate HTTP responses using Spring's `ProblemDetail`.

### Project Structure

```text
library-system/
├── database/
│   ├── schema.sql          # Application database schema
│   ├── schema-test.sql     # Integration test schema
│   ├── data.sql            # Development/test seed data
│   ├── drop.sql            # Test schema cleanup
│   └── reset.sql           # Test data reset
├── src/
│   ├── main/
│   │   ├── java/com/pawel/library/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── security/
│   │   │   ├── Book.java
│   │   │   ├── User.java
│   │   │   ├── Role.java
│   │   │   ├── Status.java
│   │   │   └── LibraryApplication.java
│   │   └── resources/application.properties
│   └── test/
│       ├── java/com/pawel/library/
│       └── resources/application-test.properties
└── pom.xml
```

The original console-based JDBC implementation is also retained under `src/main/java`.

## Database Design

The core domain model consists of two entities: `User` and `Book`.

```text
users (1) ─────────── (0..*) books
       id <────────── user_id
```

A user can borrow multiple books, while each book can have at most one current borrower. The relationship is represented using JPA's `@OneToMany` and `@ManyToOne` mappings, with a nullable foreign key in the `books` table.

| Table | Important fields |
| --- | --- |
| `users` | `id`, `name`, `email`, `role`, `password_hash` |
| `books` | `id`, `title`, `author`, `status`, `user_id`, `version` |

Book availability is represented by the Java `Status` enum (`AVAILABLE` or `BORROWED`), mapped to the native PostgreSQL `book_status` enum. User roles are represented by `USER` and `ADMIN` values. New registrations default to `USER`.

The database enforces unique email addresses and referential integrity. The current model stores active borrowing relationships rather than historical loan records.

## Concurrency and Data Integrity

### Concurrent Book Borrowing

The `Book` entity uses JPA optimistic locking:

```java
@Version
private Long version;
```

Hibernate includes the current version in its update condition. If two transactions read the same available book and attempt to borrow it, a conflicting update is detected when the expected version no longer matches the database. Optimistic locking exceptions are translated into `409 Conflict` responses.

The service also rejects attempts to borrow a book that is already unavailable. Together, these mechanisms prevent two concurrent requests from successfully borrowing the same book.

An integration test submits ten concurrent borrowing requests using `ExecutorService`, `CountDownLatch` and `Future`:

| Expected result | Requests |
| --- | ---: |
| `200 OK` | 1 |
| `409 Conflict` | 9 |

The test exercises the HTTP, service and persistence layers. A conflict may result from the availability check or optimistic locking, depending on transaction timing.

### Concurrent User Registration

Email addresses are normalized before persistence. An application-level duplicate check provides an informative error, while a database unique constraint protects against race conditions in which multiple requests pass the initial check simultaneously.

Duplicate registration attempts return `409 Conflict`. A multithreaded integration test submits ten requests for the same email address and verifies that exactly one account is created, with the remaining nine requests rejected.

## Security

The current security implementation includes:

- BCrypt password hashing with a cost factor of 12.
- Password validation requiring 12–72 UTF-16 code units (Java string length) and a maximum of 72 UTF-8 bytes to respect BCrypt's input limit.
- Password hashes excluded from API responses; plaintext passwords are not stored in the database.
- Public access to registration and read-only book catalogue endpoints.
- Authentication requirements for all remaining API endpoints.
- Stateless session configuration in preparation for bearer-token authentication.
- Database credentials supplied through environment variables rather than hardcoded in application configuration.

A disabled manual development utility is included for generating dummy BCrypt hashes and benchmarking hashing performance. In one local single-threaded WSL benchmark, a cost factor of 12 averaged approximately 223 ms per hash across 100 operations. Results are hardware-dependent.

**Current limitations:** The application does not yet issue or validate JWTs, enforce role-specific permissions or associate borrowing operations with the authenticated account. Protected endpoints are currently tested with Spring Security's mock authentication support rather than a real login flow. CSRF protection is disabled in preparation for stateless bearer-token authentication. The current configuration is intended for local development, not public production deployment.

## REST API

### Books

| Method | Endpoint | Description | Success | Access |
| --- | --- | --- | --- | --- |
| GET | `/books` | Retrieve the catalogue | 200 | Public |
| GET | `/books/{id}` | Retrieve a book | 200 | Public |
| POST | `/books` | Create a book | 201 | Protected |
| PUT | `/books/{id}` | Update a book | 200 | Protected |
| DELETE | `/books/{id}` | Delete a book | 204 | Protected |
| POST | `/books/{bookId}/borrow/{userId}` | Borrow a book | 200 | Protected |
| POST | `/books/{bookId}/return` | Return a book | 200 | Protected |

### Users

| Method | Endpoint | Description | Success | Access |
| --- | --- | --- | --- | --- |
| POST | `/users` | Register a user | 201 | Public |
| GET | `/users` | Retrieve all users | 200 | Protected |
| GET | `/users/{id}` | Retrieve a user | 200 | Protected |
| PUT | `/users/{id}` | Update a user | 200 | Protected |
| DELETE | `/users/{id}` | Delete a user | 204 | Protected |
| GET | `/users/{id}/books` | Retrieve a user's borrowed books | 200 | Protected |

### Error Responses

| HTTP status | Meaning |
| --- | --- |
| `400 Bad Request` | Invalid request data |
| `403 Forbidden` | Access rejected by the current security configuration |
| `404 Not Found` | Requested resource does not exist |
| `409 Conflict` | Duplicate email, lending rule violation or conflicting update |
| `500 Internal Server Error` | Unexpected server or database failure |

### Example Requests

Retrieve the public catalogue:

```bash
curl http://localhost:8080/books
```

Register a new user (local development example):

```bash
curl -i -X POST http://localhost:8080/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Demo User","email":"demo@example.com","password":"DemoPassword123!"}'
```

A successful registration returns `201 Created` with the user's ID, name, normalized email and default role, without exposing password data. Use a new email address when repeating the example.

Protected endpoint examples are intentionally omitted until the login and token authentication flow is implemented.

## Getting Started

### Prerequisites

- JDK 21
- Maven
- PostgreSQL
- Git

### 1. Clone the repository

```bash
git clone https://github.com/pawelkurek95-stack/library-system.git
cd library-system
```

### 2. Configure PostgreSQL

Create an empty database named `librarydb` using pgAdmin or PostgreSQL's command-line tools. The application expects PostgreSQL at `localhost:5432` by default.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/librarydb
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=none
```

Initialize the empty database using `database/schema.sql`. This script uses PostgreSQL syntax and can be loaded with `psql`:

```bash
psql -h localhost -U your_postgresql_username -d librarydb \
  -v ON_ERROR_STOP=1 -f database/schema.sql
```

The schema is a SQL export; review any PostgreSQL version or database-role requirements before importing it. Automated schema migrations are not yet configured.

Optionally populate the empty schema with dummy development data:

```bash
psql -h localhost -U your_postgresql_username -d librarydb \
  -v ON_ERROR_STOP=1 -f database/data.sql
```

Seed accounts are for local development and testing only. Do not use them in a production database. Hibernate does not automatically create or modify the schema.

### 3. Set environment variables

For Linux, macOS or WSL (Bash):

```bash
export DB_USERNAME=your_postgresql_username
read -rsp 'PostgreSQL password: ' DB_PASSWORD; echo
export DB_PASSWORD
```

Alternatively, in IntelliJ IDEA, open **Run → Edit Configurations**, select `LibraryApplication` and set `DB_USERNAME` and `DB_PASSWORD` in the environment variables field. Keep configurations containing credentials local.

### 4. Run the application

```bash
mvn spring-boot:run -Dspring-boot.run.main-class=com.pawel.library.LibraryApplication
```

The public REST API is available at `http://localhost:8080/books` once the application starts. When accessing a Windows-hosted server from WSL, the host address may differ depending on the networking configuration.

## Automated Testing

Integration tests use `@SpringBootTest`, `MockMvc`, JUnit 5, Spring Security Test and a real PostgreSQL database. The test profile targets a separate database named `library_test_db` to isolate test operations from application data.

| Test class | Coverage |
| --- | --- |
| `BookControllerTest` | Catalogue CRUD, borrowing, returning and concurrent borrowing |
| `UserControllerTest` | Registration, email normalization, duplicate registration, password validation, hash verification and authentication requirements |
| `GlobalExceptionHandlerTest` | Exception-to-HTTP-response mapping |

The controller integration tests verify the database name before rebuilding the test schema. They reset and seed test data between tests. Authentication is simulated with `@WithMockUser` and per-request mock identities for concurrent requests, while the actual business logic and database interactions are exercised.

To run the current Spring test suite:

1. Create a separate empty PostgreSQL database named `library_test_db`.
2. Ensure `DB_USERNAME` and `DB_PASSWORD` are set and the database user has permission to create and modify objects in that test database.
3. Run the following from the project root:

```bash
mvn -Dtest=BookControllerTest,UserControllerTest,GlobalExceptionHandlerTest test
```

The three listed test classes have passed in the local development environment. The original JDBC tests are retained separately and are not included in this command because their database isolation requires review. The manual `PasswordGeneratorTest` utility is disabled by default.

## Development Roadmap

- Implement login and RSA-signed JWT authentication.
- Enforce role-based authorization and account ownership checks; derive the borrower identity from authentication instead of the request path.
- Introduce Flyway database migrations and Docker-based local development.
- Add OpenAPI documentation and continuous integration.
- Extend the lending model with borrowing history.
- Review and isolate legacy JDBC tests.

## Project Evolution

The original JDBC implementation provided experience with SQL, database connections and manual data mapping. The Spring Boot implementation builds on that foundation with dependency injection, layered architecture, entity lifecycle management, transaction boundaries, concurrent operations and security.

The project's focus is on understanding and applying backend engineering principles, from HTTP request handling through to database consistency and automated verification.
