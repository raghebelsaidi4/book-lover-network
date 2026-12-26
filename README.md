# Book Lover Network

A RESTful backend application built with Spring Boot that enables readers to share books with one another. Users can register and authenticate, add and manage books, make books available for borrowing, manage borrowing and return requests, and submit ratings and reviews.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration and Services](#configuration-and-services)
- [API Reference](#api-reference)
- [Usage Examples](#usage-examples)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Security](#security)

## Features

- User registration, email-based account activation, and JWT authentication.
- Add, retrieve, and manage books, including their archived and shareable status.
- Browse available books with pagination.
- Borrow books and submit return requests, which can be approved by the book owner.
- Retrieve books owned, borrowed, and returned by the authenticated user.
- Upload and manage book cover images.
- Submit ratings and comments, and retrieve reviews for specific books.
- PostgreSQL for persistent data storage and Liquibase for database schema versioning and migrations.
- Redis-based caching to improve application performance.
- Spring Security and JWT for securing API endpoints.
- OpenAPI/Swagger documentation.
- Spring Boot Actuator endpoints for application health and metrics monitoring.
- Docker Compose infrastructure for local development, including email and monitoring services.

## Technology Stack

- **Java 17**
- **Spring Boot**
- Spring Web MVC
- Spring Security and JSON Web Token (JWT)
- Spring Data JPA and Hibernate
- PostgreSQL
- Liquibase
- Redis
- Spring Mail and Thymeleaf
- Springdoc OpenAPI / Swagger UI
- Docker Compose
- Prometheus and Grafana
- Redis Exporter
- Maven Wrapper

## Prerequisites

Make sure the following tools are installed:

- JDK 17 or later.
- Docker with Docker Compose.
- Git.

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/raghebelsaidi4/book-lover-network.git
cd book-lover-network/book-lover-network-api
```

### 2. Start the Supporting Services

Start the local infrastructure using Docker Compose:

```bash
docker compose up -d
```

This command starts the supporting services, including the databases, email testing service, and monitoring tools. **It does not start the Spring Boot application itself.**

### 3. Run the Tests (Optional)

```bash
./mvnw test
```

### 4. Start the Application

```bash
./mvnw spring-boot:run
```

By default, the application starts at:

```text
http://localhost:8081
```

The API base path is:

```text
/api/v1
```

### Stopping the Local Services

To stop the containers while preserving their persistent volumes:

```bash
docker compose down
```

> **Warning:** The following command removes the persistent volumes and deletes locally stored data, including database and Redis data. Use it only when you intentionally want to reset your development environment.

```bash
docker compose down -v
```

## Configuration and Services

Spring Boot configuration files are located in:

- `book-lover-network-api/src/main/resources/application.yaml`
- `book-lover-network-api/src/main/resources/application-dev.yml`

Local infrastructure is configured in:

- `book-lover-network/docker-compose.yml`

### Local Services

| Service | Local Address | Description |
|---|---|---|
| REST API | `http://localhost:8088/api/v1` | Application API |
| PostgreSQL | `localhost:5433` | `book_lover_network` database |
| Redis | `localhost:6380` | Application caching |
| MailDev UI | `http://localhost:1080` | View locally captured emails |
| MailDev SMTP | `localhost:1025` | Local SMTP server |
| Prometheus | `http://localhost:9090` | Metrics collection and querying |
| Grafana | `http://localhost:3000` | Monitoring dashboards |
| Redis Exporter | `localhost:9121` | Redis metrics exporter |

During registration, the application sends an account activation email through the local MailDev service. Open the MailDev UI to view the captured email.

The account activation endpoint is:

```http
GET /api/v1/auth/activate-account?token=...
```


Liquibase manages database schema changes during application startup.

The maximum configured request and file upload size is **5 MB**.

## API Reference

Protected endpoints require a JWT in the `Authorization` request header. Authentication, documentation, and other explicitly permitted endpoints are accessible without authentication.

Obtain a JWT through the `/auth/authenticate` endpoint and include it in subsequent protected requests:

```http
Authorization: Bearer <JWT_TOKEN>
```

All endpoints listed below are prefixed with:

```text
http://localhost:8088/api/v1
```

### Authentication and Account Management

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/auth/register` | Register a new user and send an account activation email. |
| `POST` | `/auth/authenticate` | Authenticate a user and receive a JWT. |
| `GET` | `/auth/activate-account?token={token}` | Activate a user account using the email activation token. |

### Books and Borrowing

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/books` | Add a book for the authenticated user. |
| `GET` | `/books` | Retrieve shareable books with pagination. |
| `GET` | `/books/{book-id}` | Retrieve a book by its ID. |
| `GET` | `/books/owner` | Retrieve books owned by the authenticated user. |
| `GET` | `/books/borrowed` | Retrieve books borrowed by the authenticated user. |
| `GET` | `/books/returned` | Retrieve returned books. |
| `PATCH` | `/books/shareable/{book-id}` | Toggle a book's shareable status. |
| `PATCH` | `/books/archived/{book-id}` | Toggle a book's archived status. |
| `POST` | `/books/borrow/{book-id}` | Borrow an available book. |
| `PATCH` | `/books/borrow/return/{book-id}` | Submit a book return request. |
| `PATCH` | `/books/borrow/return/approve/{book-id}` | Approve a return request as the book owner. |
| `POST` | `/books/cover/{book-id}` | Upload a book cover using `multipart/form-data` with a `file` field. |

The following endpoints support pagination through the `page` and `size` query parameters:

- `/books`
- `/books/owner`
- `/books/borrowed`
- `/books/returned`

Default pagination values:

- `page`: `0`
- `size`: `10`

### Ratings and Reviews

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/feedbacks` | Submit a rating and comment for a book. |
| `GET` | `/feedbacks/book/{book-id}` | Retrieve paginated reviews for a specific book. |

Rating values must be between **1 and 5**.

The reviews endpoint supports:

- `page`: `0` by default.
- `size`: `10` by default, with a maximum value of `50`.

### API Documentation and Health Checks

| Resource | URL                                                  |
|---|------------------------------------------------------|
| Swagger UI | `http://localhost:8081/api/v1/swagger-ui/index.html` |
| OpenAPI JSON | `http://localhost:8081/api/v1/v3/api-docs`           |
| Actuator Health | `http://localhost:8081/api/v1/actuator/health`       |

### Book Request Example

```json
{
  "title": "Clean Code",
  "authorName": "Robert C. Martin",
  "isbn": "9780000000000",
  "synopsis": "A practical guide to writing clean and maintainable code.",
  "shareable": true
}
```

### Feedback Request Example

```json
{
  "note": 5,
  "comment": "An enjoyable and informative book.",
  "bookId": 1
}
```

## Usage Examples

### 1. Register a New User

```bash
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"firstname":"Reader","lastname":"Example","email":"reader@example.com","password":"ChangeThisPassword123!","dateOfBirth":"2000-05-15"}'
```

### 2. Authenticate and Obtain a JWT

```bash
curl -X POST http://localhost:8081/api/v1/auth/authenticate \
  -H 'Content-Type: application/json' \
  -d '{"email":"reader@example.com","password":"ChangeThisPassword123!"}'
```

After activating the account, use the returned `token` value to access protected endpoints.

### 3. Add a Book

```bash
curl -X POST http://localhost:8081/api/v1/books \
  -H 'Authorization: Bearer <JWT_TOKEN>' \
  -H 'Content-Type: application/json' \
  -d '{"title":"Clean Code","authorName":"Robert C. Martin","isbn":"9780000000000","synopsis":"A guide to writing clean code.","shareable":true}'
```

## Testing

Run the unit and integration tests included in the project:

```bash
cd book-lover-network-api
./mvnw test
```

To build the application package:

```bash
./mvnw clean package
```

## Project Structure

```text
## Project Structure

```text
book-lover-network/
│
├── .github/                              # GitHub configuration and workflows
│
├── book endpoints/                       # Book-related API documentation
│
├── book-lover-network-api/                # Spring Boot backend application
│
├── feedback endpoints/                   # Feedback-related API documentation
│
├── monitoring/                            # Monitoring and observability configuration
│
├── register & authenticate endpoints/    # Authentication API documentation
│
├── uploads/                               # Uploaded files storage
│
├── .gitignore                             # Git ignored files and directories
├── docker-compose.yml                     # Multi-container application setup
├── Dockerfile                             # Backend Docker image configuration
├── qodana.yaml                            # Qodana code quality configuration
└── README.md                              # Project documentation
```

**Main Components:**

- **Backend Application:** Contains the Spring Boot REST API and business logic.
- **API Documentation:** Organized endpoint documentation for books, feedback, registration, and authentication.
- **Monitoring:** Configuration files for application monitoring and metrics collection.
- **Uploads:** Stores files uploaded through the application.
- **Docker:** Provides containerization and service orchestration.



## Security

The current application configuration and Docker Compose setup are intended for local development.

Before deploying to a production environment:

- Replace all local credentials and JWT secrets with secure, externally managed values.
- Configure production database and email credentials through secure environment-specific configuration.
- Enable HTTPS.
- Restrict access to sensitive Actuator endpoints.
- Use strong, unique secrets and rotate them when necessary.
- Never commit `.env` files, access tokens, passwords, or private keys to Git.
