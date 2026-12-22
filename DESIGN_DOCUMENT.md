# Technical Design Document
## Candidate Management System

## 1. Purpose

The Candidate Management System is a Java-based REST API for storing and managing candidate information. It supports candidate creation, retrieval, updating, deletion, searching, filtering, pagination, and sorting.

The implementation uses Spring Boot and PostgreSQL. The design separates HTTP handling, business logic, persistence, data transfer, and query construction to keep responsibilities clear.

## 2. Technology Stack

| Technology | Use in this project |
|---|---|
| Java 17 | Application language and runtime target |
| Spring Boot 4.2.1 | Application framework |
| Spring Web MVC | REST endpoints |
| Spring Data JPA / Hibernate | ORM and persistence |
| PostgreSQL 16 | Relational database |
| Flyway | Versioned database migrations |
| Jakarta Bean Validation | Request validation |
| MapStruct | Entity/DTO mapping |
| Lombok | Boilerplate reduction |
| Maven | Dependency and build management |
| Docker / Docker Compose | Container build and local orchestration |
| JUnit 5 / Spring Boot Test | Automated tests |
| Testcontainers | PostgreSQL-backed integration tests |
| Springdoc OpenAPI | Swagger UI and API specification |

## 3. Architecture

The application follows a layered architecture:

```text
HTTP Client
    |
    v
CandidateController
    |
    v
CandidateService / CandidateServiceImpl
    |
    +----------------------+
    |                      |
    v                      v
CandidateMapper      CandidateSpecification
    |                      |
    +----------+-----------+
               |
               v
      CandidateRepository
               |
               v
          PostgreSQL
```

### Controller layer

`CandidateController` exposes the `/api/candidates` REST resource. It accepts HTTP requests, applies request validation where configured, delegates business operations to the service, and returns HTTP responses.

### Service layer

`CandidateServiceImpl` contains the use-case logic: checking candidate email uniqueness, loading existing candidates, applying specifications, mapping entities to response DTOs, and writing application logs. Write operations are transactional; read operations use read-only transactions where appropriate.

### Repository layer

`CandidateRepository` extends `JpaRepository` for standard CRUD and `JpaSpecificationExecutor` for dynamic queries. It also declares `existsByEmail` and `existsByPhone` derived query methods. The current service uses the email existence check; the phone check is available in the repository but is not currently called by the service.

### Specification layer

`CandidateSpecification` builds reusable JPA criteria predicates. Optional filter criteria can be combined to form a database query without creating a separate repository method for every combination.

### Mapping and DTO layers

Request and response records separate the API contract from the persistence entity. `CandidateMapper` handles conversion between `CandidateRequestDto`, `Candidate`, and `CandidateResponseDto`.

## 4. Data Model

The main entity is `Candidate`, stored in the `candidates` table.

| Field | Meaning |
|---|---|
| `id` | Generated primary key |
| `name` | Candidate name |
| `email` | Candidate email; unique |
| `phone` | Candidate phone number; unique when non-null |
| `experience` | Professional experience, stored as `NUMERIC(5,2)` |
| `skills` | Set of skills stored in a separate collection table |
| `noticePeriod` | Enum stored as a string |
| `lwd` | Last working date |
| `currentCompany` | Current employer |
| `currentLocation` | Candidate location |
| `createdAt` | Creation timestamp |
| `updatedAt` | Last-update timestamp |

Candidate skills are stored in `candidate_skills`, linked to `candidates` through `candidate_id`. The migration defines a foreign key with `ON DELETE CASCADE` and a unique constraint on `(candidate_id, skill)`.

The entity uses lifecycle callbacks to populate `createdAt` and `updatedAt`.

### Constraints

- Candidate email is unique.
- Candidate phone is unique at the database level.
- Candidate name, email, experience, notice period, and timestamps are non-null.
- Experience must be non-negative in the database.
- A candidate cannot have the same skill more than once.

The database schema is managed through Flyway migrations:
- `V1__create_candidate_tables.sql`
- `V2__create_candidate_skills_table.sql`
- `V3__create_candidate_indexes.sql`

Hibernate is configured with `ddl-auto=validate`, so Hibernate validates the schema rather than creating or modifying it.

## 5. API Design

Base path: `/api/candidates`

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/candidates` | Create a candidate |
| `GET` | `/api/candidates` | List candidates with pagination and sorting |
| `GET` | `/api/candidates/{candidateId}` | Retrieve one candidate |
| `PUT` | `/api/candidates/{candidateId}` | Update a candidate |
| `DELETE` | `/api/candidates/{candidateId}` | Delete a candidate |
| `GET` | `/api/candidates/search?keyword=...` | Search by name, email, or skill |
| `GET` | `/api/candidates/filter` | Filter using supported criteria |

The list, search, and filter endpoints accept Spring Data pagination and sorting parameters. The default page size is 10 and the default sort is by `id` ascending.

Example:

```http
GET /api/candidates?page=0&size=10&sort=id,asc
GET /api/candidates/search?keyword=java&page=0&size=10
GET /api/candidates/filter?skill=Java&minExperience=2&maxExperience=5&location=Hyderabad
```

The filter DTO defines `keyword`, `skill`, `minExperience`, `maxExperience`, `noticePeriod`, `location`, and `currentCompany`. **Implementation note:** the current `CandidateServiceImpl.filterCandidates` combines skill, experience, notice period, location, and company predicates, but does not currently apply the DTO's `keyword` field. Do not describe keyword as an active filter until this is implemented and tested.

## 6. Validation and Error Handling

`CandidateRequestDto` uses Jakarta Bean Validation constraints, including:
- Required, non-blank candidate name and email.
- Email format validation.
- Maximum field lengths.
- Phone number pattern validation when supplied.
- Required, non-negative experience with numeric precision constraints.
- At least one non-blank skill.
- Required notice period.

`CandidateFilterRequestDto` constrains the optional experience bounds.

`GlobalHandlerException` maps selected application errors into `ErrorResponseDto`:
- Candidate not found -> HTTP 404.
- Duplicate email -> HTTP 409.
- Invalid request body -> HTTP 400.

The error response contains a timestamp, HTTP status, error label, message, and request path.

**Known error-handling gap:** the database has a unique constraint on phone, but the current service does not perform a corresponding duplicate-phone check and the global handler does not explicitly map database integrity exceptions. A duplicate phone may therefore produce an unhandled server error. Consider adding a domain exception and mapping the relevant integrity violation to HTTP 409.

## 7. Database and Configuration

Common settings are in `application.properties`. Database URLs are profile-specific:
- `application-local.properties`: `localhost:5432`
- `application-docker.properties`: `postgres:5432`

The Docker Compose configuration activates the `docker` profile. Database credentials are supplied through the `DB_PASSWORD` environment variable / `.env` file.

Flyway runs migrations at application startup. PostgreSQL data is persisted through the named Docker volume `candidate_management_data`.

The Compose file includes a PostgreSQL health check and configures the application to wait for the database service to become healthy before starting.

## 8. Testing Strategy

The repository contains three main test areas:

1. **Service unit tests** (`CandidateServiceImplTest`): exercise service behavior with mocked dependencies.
2. **Controller tests** (`CandidateControllerTest`): use `@WebMvcTest` and MockMvc to verify HTTP behavior, validation, status codes, and request handling.
3. **Integration tests** (`CandidateIntegrationTest`): start the Spring application and use a real PostgreSQL Testcontainer to exercise the candidate lifecycle through HTTP endpoints.

`AbstractIntegrationTest` creates a PostgreSQL 16 container and supplies its connection properties through `@DynamicPropertySource`. This makes integration tests independent of a manually managed local database.

Run the test suite with:

```bash
mvn clean verify
```

The Docker image is built in a multi-stage Dockerfile. The build stage packages the application with tests skipped; the separate Maven verification command is the test execution step.

## 9. API Documentation

Springdoc OpenAPI is included. When the application is running:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 10. Security and Current Scope

The current project is a candidate-management API and does **not** implement authentication or authorization. It should therefore be treated as a development/assignment implementation, not exposed publicly with real candidate personal data without adding appropriate access controls.

Before production use, add authentication, role-based authorization, transport security, secrets management, rate limiting, audit controls, and privacy/data-retention policies. Restrict access to candidate contact information and avoid logging sensitive personal data.

## 11. Design Trade-offs

- **Relational database:** candidate details have structured fields, uniqueness rules, and a one-to-many-like collection of skills, making PostgreSQL a suitable fit.
- **Element collection for skills:** the skill strings are stored separately without introducing a full Skill entity. This keeps the model simple for the current requirements. A normalized Skill entity may be preferable if skills later need metadata, aliases, or global analytics.
- **JPA Specifications:** dynamic predicates make optional filters composable and maintainable.
- **DTOs:** API payloads do not expose persistence entities directly.
- **Flyway plus Hibernate validation:** schema changes are explicit and versioned; Hibernate checks entity/schema compatibility.
- **Testcontainers:** integration tests use the same database engine as the application rather than an in-memory substitute.

## 12. Known Limitations / Follow-up Work

- Apply the `keyword` field in `CandidateFilterRequestDto`, or remove it from the DTO/documentation if it is not intended to be supported.
- Add duplicate-phone validation and map database integrity violations to a suitable client error.
- Validate pagination limits and allowed sort fields to prevent excessively large pages and unintended sort properties.
- Add authentication and authorization before handling real candidate data.
- Review search indexes against actual query plans. The current B-tree indexes may not accelerate case-insensitive substring searches using `lower(column) LIKE '%term%'`; PostgreSQL trigram or full-text search may be more suitable at larger scale.
- Add observability, API-level rate limiting, and audit logging before production deployment.
