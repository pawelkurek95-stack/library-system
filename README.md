# Library Management System

A Java backend application for managing a library catalogue, users and book lending, built with Spring Boot, Spring Data JPA and PostgreSQL.

The project began as a console-based application using JDBC and SQL. It has since evolved into a layered REST API, replacing manual database access with JPA repositories and Hibernate-managed persistence while retaining the original implementation as a reference.

## Technology Stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Application and business logic |
| Spring Boot 3.5.4 | Application configuration and REST API |
| Spring MVC | HTTP request handling and JSON responses |
| Spring Data JPA | Repository abstraction and database access |
| Hibernate | Object-relational mapping and entity lifecycle management |
| PostgreSQL | Relational database |
| Maven | Dependency management and build automation |
| JUnit 5 / Spring Boot Test | Test infrastructure (in progress) |

## Features

- REST API for creating, retrieving, updating and deleting books.
- Persistent storage of books, users and borrowing relationships in PostgreSQL.
- Book availability represented by a Java enum mapped to a native PostgreSQL enum.
- Bidirectional entity relationship between users and borrowed books.
- Service-layer business logic and transaction management.
- Hibernate dirty checking for updating managed entities.
- HTTP status codes for API responses, including missing resources.
- Database credentials supplied through environment variables rather than hardcoded in application configuration.

The borrowing and returning workflow and automated integration tests are currently under development.

## Architecture

The Spring Boot implementation follows a layered architecture, separating HTTP request handling, business logic and persistence.

```text
HTTP Client
    |
    v
REST Controller
    |
    v
Service Layer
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

The controller delegates requests to the service layer, which handles application logic and transaction boundaries. Repository interfaces provide database operations through Spring Data JPA. Hibernate maps Java entities to relational tables and manages changes to persistent objects.

### Project Structure

```text
src/
├── main/
│   ├── java/
│   │   └── com/pawel/library/
│   │       ├── controller/
│   │       ├── repository/
│   │       ├── service/
│   │       ├── Book.java
│   │       ├── User.java
│   │       ├── Status.java
│   │       └── LibraryApplication.java
│   └── resources/
│       └── application.properties
└── test/
    ├── java/
    └── resources/
        └── application-test.properties
```

The original console-based JDBC implementation is also retained under `src/main/java`.

## REST API

The application exposes the following book management endpoints:

| Method | Endpoint | Description | Success status |
| --- | --- | --- | --- |
| GET | `/books` | Retrieve all books | 200 OK |
| GET | `/books/{id}` | Retrieve a book by ID | 200 OK |
| POST | `/books` | Create a book | 201 Created |
| PUT | `/books/{id}` | Update a book's title and author | 200 OK |
| DELETE | `/books/{id}` | Delete a book | 204 No Content |

Requests for a nonexistent book through the retrieve, update or delete endpoints return `404 Not Found`.

### Example Requests

Retrieve all books:

```bash
curl http://localhost:8080/books
```

Create a book:

```bash
curl -X POST http://localhost:8080/books \
  -H 'Content-Type: application/json' \
  -d '{"bookName":"The Hobbit","author":"J.R.R. Tolkien"}'
```

Update a book:

```bash
curl -X PUT http://localhost:8080/books/1 \
  -H 'Content-Type: application/json' \
  -d '{"bookName":"The Lord of the Rings","author":"J.R.R. Tolkien"}'
```

Replace `1` with an existing book ID when testing update or delete requests.

## Database Design

The core domain model consists of two entities: `Book` and `User`.

```text
users (1) ─────────── (0..*) books
       id <────────── user_id
```

A user can borrow multiple books, while each book can have at most one current borrower. The relationship is represented using JPA's `@OneToMany` and `@ManyToOne` mappings, with the foreign key stored in the `books` table.

A book's availability is represented by the `Status` enum (`AVAILABLE` or `BORROWED`), mapped to the PostgreSQL `book_status` enum type. The current model represents active borrowing relationships rather than historical loan records.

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

The application expects a PostgreSQL database named `librarydb` running on `localhost:5432` by default.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/librarydb
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=none
```

The database must already contain the required schema, including the `books` and `users` tables, their relationship and the native `book_status` enum. Hibernate does not automatically create or modify the schema. A reproducible schema initialization script is a planned addition; a newly created empty database is not sufficient to run the API yet.

### 3. Set environment variables

For Linux, macOS or WSL (Bash):

```bash
export DB_USERNAME=your_postgresql_username
read -rsp 'PostgreSQL password: ' DB_PASSWORD; echo
export DB_PASSWORD
```

Alternatively, in IntelliJ IDEA, open **Run → Edit Configurations**, select `LibraryApplication` and set `DB_USERNAME` and `DB_PASSWORD` in the environment variables field. Keep the configuration containing credentials local.

### 4. Run the application

```bash
mvn spring-boot:run
```

Once started successfully, the REST API is available at `http://localhost:8080/books`. When accessing a Windows-hosted server from WSL, the host address may differ depending on the networking configuration.

## Testing

The project is being extended with JUnit and Spring Boot integration testing. A separate PostgreSQL database, `library_test_db`, and a dedicated `application-test.properties` configuration have been introduced to isolate tests from application data.

The intended integration test setup uses the Spring `test` profile and MockMvc to exercise HTTP endpoints against the application and its persistence layer.

Test database schema initialization and verification of the test suite are still in progress.

## Development Roadmap

- Complete borrowing and returning endpoints and enforce lending rules.
- Add reproducible PostgreSQL schema initialization and migrations.
- Complete repository and REST API integration tests.
- Introduce request and response DTOs, input validation and consistent error responses.
- Handle concurrent borrowing requests and maintain data consistency.
- Introduce borrowing history and extend user management.

## Project Evolution

This project documents the transition from direct JDBC-based persistence to a Spring Boot backend. The original implementation provided a foundation in SQL, database connections and manual data mapping. The newer implementation builds on that foundation with dependency injection, REST controllers, repository abstractions, entity relationships and transaction management.

The focus is on building a maintainable backend and understanding the behaviour of its underlying technologies, from HTTP requests through to database operations.
