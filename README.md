# Candidate Management System

A RESTful Candidate Management System built using **Java, Spring Boot, Spring Data JPA, and PostgreSQL**. The application provides APIs to manage candidate records, including creation, updates, retrieval, deletion, searching, filtering, pagination, and sorting.

The project follows a layered architecture and uses Docker for containerized deployment, Flyway for database migrations, and Testcontainers for integration testing.

## Features

- Create, update, retrieve, and delete candidates.
- Retrieve candidates with pagination and sorting.
- Search candidates by name, email, or skills.
- Filter candidates using multiple criteria.
- Request validation using Jakarta Bean Validation.
- Centralized exception handling.
- DTO-based request and response handling.
- Database schema management using Flyway.
- PostgreSQL database integration.
- Docker and Docker Compose support.
- Integration testing using Testcontainers.
- API documentation using Swagger / OpenAPI.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| PostgreSQL 16 | Relational database |
| Flyway | Database migrations |
| Jakarta Validation | Request validation |
| Maven | Build and dependency management |
| Docker | Containerization |
| Docker Compose | Multi-container orchestration |
| Testcontainers | Integration testing |
| JUnit 5 | Unit and integration testing |
| Swagger / OpenAPI | API documentation |
| Lombok | Boilerplate code reduction |

## Project Architecture

The application follows a layered architecture:

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
PostgreSQL Database
```

- **Controller Layer:** Handles HTTP requests and responses.
- **Service Layer:** Contains business logic.
- **Repository Layer:** Handles database operations using Spring Data JPA.
- **DTO Layer:** Transfers request and response data.
- **Entity Layer:** Represents database tables.
- **Exception Layer:** Handles application exceptions centrally.

## Prerequisites

To run this project locally, install:

- Java 17 or later.
- Docker Desktop.
- Maven (if running Maven commands directly).

Docker is required for running the application and Testcontainers-based integration tests.

## Run the Application Using Docker

Clone the repository:

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd candidate-management-system
```


Build and start the application:

```bash
Open the docker Desktop in System and run below docker command

docker compose up --build -d
```

This command:

1. Builds the Spring Boot application using the Dockerfile.
2. Starts the PostgreSQL container.
3. Waits for PostgreSQL to become healthy.
4. Starts the Spring Boot application.
5. Runs Flyway database migrations automatically.

The application will be available at:

```text
http://localhost:8080/swagger-ui/index.html

OR

http://localhost:8080
```

Check running containers:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f app
```

Stop the application:

```bash
docker compose down
```

**Note:** Database data is persisted using a Docker volume. Running `docker compose down` does not delete the database volume.

## Running Tests

The project uses JUnit 5 and Testcontainers for automated testing.

Testcontainers automatically starts a temporary PostgreSQL container during integration tests. There is no need to manually start a PostgreSQL database for testing.

Run all tests:

```bash
mvn clean verify
```

This command:

- Cleans previous build files.
- Compiles the application.
- Executes unit tests.
- Executes integration tests using Testcontainers.
- Verifies the Maven build.

## API Documentation

Swagger UI provides interactive API documentation.

Once the application is running, access:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## REST API Endpoints

Base URL:

```text
http://localhost:8080/api/candidates
```

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/candidates` | Create a candidate |
| PUT | `/api/candidates/{candidateId}` | Update a candidate |
| GET | `/api/candidates` | Retrieve all candidates |
| GET | `/api/candidates/{candidateId}` | Retrieve candidate by ID |
| DELETE | `/api/candidates/{candidateId}` | Delete a candidate |
| GET | `/api/candidates/search?keyword={keyword}` | Search candidates |
| GET | `/api/candidates/filter` | Filter candidates |

### Pagination and Sorting

The listing, search, and filter endpoints support pagination and sorting.

Example:

```http
GET /api/candidates?page=0&size=10&sort=id,asc
```

Parameters:

- `page`: Page number (zero-based).
- `size`: Number of records per page.
- `sort`: Field and direction.

### Search Example

```http
GET /api/candidates/search?keyword=java&page=0&size=10
```

### Filter Example

```http
GET /api/candidates/filter?page=0&size=10
```

Add the supported filter fields as query parameters according to `CandidateFilterRequestDto`.

## Database Migration

Flyway manages database schema changes.

Migration scripts are maintained under:

```text
src/main/resources/db/migration/
```

Flyway automatically applies pending migrations when the application starts.

Hibernate uses schema validation to ensure the entity mappings match the database schema.

## Docker Architecture

The application runs using two Docker services:

| Service | Description |
|---|---|
| `app` | Spring Boot REST API |
| `postgres` | PostgreSQL database |

Docker Compose manages service startup, database health checks, networking, and persistent database storage.

## Testing Strategy

The project includes:

- Unit tests for service-layer business logic.
- Integration tests for application and database interactions.
- Testcontainers-based PostgreSQL testing.
- Automated schema migration testing through Flyway.

## Future Enhancements

- Authentication and authorization using Spring Security.
- Role-based access control.
- Cloud deployment.
- CI/CD pipeline integration.

## Author

**Mittapally Prudhvi Kumar**

Java Backend Developer

