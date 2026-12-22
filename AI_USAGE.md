# AI Usage Document
## Candidate Management System

## 1. Purpose

I used ChatGPT as a development assistant while building this project. It helped me understand concepts, troubleshoot errors, and improve the project configuration. I reviewed the suggestions and tested the changes before using them.

## 2. Where I Used AI

I used ChatGPT mainly for:

- Understanding Java and Spring Boot concepts.
- Dockerfile and Docker Compose configuration.
- Fixing PostgreSQL connection and startup issues.
- Configuring PostgreSQL health checks in Docker Compose.
- Setting up Testcontainers for integration testing.
- Fixing timezone-related test issues.
- Understanding Spring profiles and application properties.
- Preparing README and project documentation.

## 3. Examples of AI Assistance

**Docker configuration:** AI helped me understand multi-stage Docker builds and how to package the Spring Boot application into a Docker image.

**Database startup:** I learned that starting the PostgreSQL container does not always mean the database is ready. Based on this, I added a health check and `service_healthy` dependency.

**Integration testing:** AI helped me understand Testcontainers and how to use a separate PostgreSQL container for integration tests.

**Configuration:** I used AI to understand how common properties and local/Docker-specific properties can be separated.

**Timezone issue:** AI helped me investigate timezone-related test failures and configure the test JVM timezone.

## 4. How I Validated AI Suggestions

I did not blindly accept AI-generated suggestions. I checked them by:

- Running Maven build and tests.
- Testing service and controller functionality.
- Running PostgreSQL integration tests using Testcontainers.
- Building and starting the application using Docker Compose.
- Checking application logs and API responses.
- Reviewing the code and configuration changes.

## 5. Changes and Decisions

During development, I made changes based on my project requirements:

- Used a multi-stage Dockerfile.
- Added PostgreSQL health checks in Docker Compose.
- Used Testcontainers instead of depending on a manually started test database.
- Separated local and Docker database configurations.
- Kept the application as a layered Spring Boot project instead of introducing microservices or unnecessary infrastructure.

## 6. Recommendations Not Implemented

I did not introduce every suggested technology because the current assignment does not require them.

For example:
- Redis and Kafka were kept as possible future improvements.
- Microservices were not introduced because the current application is manageable as a single Spring Boot service.
- Authentication and authorization were not included in the current implementation scope.

## 7. My Responsibility

AI helped me during development, but I was responsible for reviewing the code, understanding the implementation, testing the changes, and deciding which suggestions to use.

## 8. Conclusion

ChatGPT helped me learn, troubleshoot, and complete parts of the development process more efficiently. I used its suggestions as guidance and verified the changes through the application, Docker, and automated tests.