# ServiceHub Backend API

Spring Boot REST API featuring:
- JWT-based authentication (register/login) with role claims
- Role-protected endpoints (ADMIN/CLIENT/PROVIDER)
- CRUD for `ServiceItem` using DTOs + validation
- Centralized JSON error responses via a global exception handler
- Unit + slice tests + integration tests

## Project overview

Main packages:
- `com.service.servicehub.controller` - REST controllers (`/api/auth`, `/api/services`)
- `com.service.servicehub.service` - business logic
- `com.service.servicehub.repository` - Spring Data JPA repositories
- `com.service.servicehub.model` - JPA entities (`User`, `ServiceItem`)
- `com.service.servicehub.config` - security + JWT filter
- `com.service.servicehub.util` - `JwtUtil`
- `com.service.servicehub.exception` - API error model + global exception handler

## Requirements

- A Java version compatible with your Spring Boot version
- A database configured via Spring datasource properties (e.g., PostgreSQL/MySQL/H2)
- A JWT secret configured in Spring properties (see below)

## Configuration

### JWT settings (required)

This app expects the following properties:
- `jwt.secret` - **must be at least 32 bytes** (HS256 requirement in `JwtUtil`)
- `jwt.expiration` - token lifetime in milliseconds (example: `3600000` for 1 hour)

Example `application.properties`:

```properties
# JWT
jwt.secret=CHANGE_ME_TO_A_LONG_RANDOM_SECRET_AT_LEAST_32_BYTES
jwt.expiration=3600000
```

### Database settings (required for persistence)

Configure your datasource in `application.properties` (or `application.yml`), for example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/servicehub
spring.datasource.username=YOUR_DB_USER
spring.datasource.password=YOUR_DB_PASS

spring.jpa.hibernate.ddl-auto=none
spring.flyway.enabled=true
```

> Note: The test suite contains an integration test configuration that uses an in-memory H2 DB and disables Flyway.

## Run locally

Use your project’s existing build setup (Maven or Gradle). Typical options:

### Maven
```bash
./mvnw spring-boot:run
```

### Gradle
```bash
./gradlew bootRun
```

The API is available at:
- `http://localhost:8080` (or whatever `server.port` is configured to)

## API endpoints

### Auth

Base path: `/api/auth`

- `POST /api/auth/register` - register user
- `POST /api/auth/login` - login, returns JWT token
- `GET /api/auth/test` - health check (public)
- `GET /api/auth/admin` - ADMIN only
- `GET /api/auth/client` - CLIENT only
- `GET /api/auth/provider` - PROVIDER only

#### Register example

```bash
curl -X POST http://localhost:8080/api/auth/register   -H "Content-Type: application/json"   -d '{
    "email": "test@example.com",
    "password": "Password123",
    "fullName": "Test User",
    "phone": "+38970111222",
    "role": "CLIENT"
  }'
```

#### Login example

```bash
curl -X POST http://localhost:8080/api/auth/login   -H "Content-Type: application/json"   -d '{
    "email": "test@example.com",
    "password": "Password123"
  }'
```

Response example:
```json
{ "token": "eyJhbGciOi..." }
```

### Service items

Base path: `/api/services`

All endpoints require `Authorization: Bearer <token>`.

- `GET /api/services` - list (supports pagination via Spring `Pageable`)
- `GET /api/services/{id}` - get by id
- `POST /api/services` - create
- `PUT /api/services/{id}` - update
- `DELETE /api/services/{id}` - delete

#### Create example

```bash
curl -X POST http://localhost:8080/api/services   -H "Content-Type: application/json"   -H "Authorization: Bearer YOUR_JWT_TOKEN"   -d '{
    "name": "Plumbing",
    "description": "Fixing pipes",
    "price": 100.00
  }'
```

#### Pagination example

```bash
curl "http://localhost:8080/api/services?page=0&size=10"   -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Validation and error responses

Validation errors return HTTP 400 with a consistent JSON shape:

```json
{
  "message": "Validation failed",
  "errors": {
    "email": "Invalid email format",
    "password": "Password must be at least 8 characters long"
  }
}
```

Other errors return:
```json
{ "message": "Some error message" }
```

## Security notes

- The JWT filter:
  - skips `/api/auth/register` and `/api/auth/login`
  - reads `Authorization: Bearer <token>`
  - validates token and sets `SecurityContext` on success
- Token values are not logged

## Tests

Run all tests using your build tool, for example:

### Maven
```bash
./mvnw test
```

### Gradle
```bash
./gradlew test
```

Test types included:
- Controller slice tests (`@WebMvcTest`)
- Service unit tests (Mockito)
- Repository tests (`@DataJpaTest`)
- Integration tests (`@SpringBootTest` + MockMvc)

Aleksandar Kitanovski