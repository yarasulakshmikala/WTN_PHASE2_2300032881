# Employee Management REST API with Professional OpenAPI Documentation

A Java 21 Spring Boot REST API for employee records with CRUD, search, validation, paging, and sorting. Springdoc builds an OpenAPI specification from the controller and DTO annotations; Swagger UI presents that contract as an interactive API reference.

## Technologies

- Java 21 and Maven
- Spring Boot 4.2.1, Spring Web MVC, Spring Data JPA
- Hibernate and MySQL Connector/J
- H2 for isolated database tests
- Jakarta Bean Validation
- Springdoc OpenAPI 3.3.0 and Swagger UI
- JUnit 5, Mockito, Spring Boot Test, and MockMvc

## Architecture and project structure

```text
src/
|-- main/
|   |-- java/com/example/employeeopenapi/
|   |   |-- config/       OpenAPI metadata
|   |   |-- controller/   HTTP routes, parameter checks, and endpoint docs
|   |   |-- dto/          Validated request, response, and page records
|   |   |-- entity/       JPA Employee entity
|   |   |-- exception/    API error model and global exception advice
|   |   |-- repository/   JpaRepository and derived finder methods
|   |   |-- service/      CRUD, search, and mapping logic
|   |   `-- EmployeeOpenApiApplication.java
|   `-- resources/application.properties
`-- test/java/com/example/employeeopenapi/
    |-- controller/       MockMvc request and response tests
    |-- integration/      Full application, H2, API, and OpenAPI tests
    |-- repository/       H2-backed JPA query tests
    `-- service/          Mockito business logic tests
postman/Employee Management OpenAPI.postman_collection.json
```

Controllers accept `EmployeeRequest` DTOs and return `EmployeeResponse` DTOs rather than exposing the JPA entity. Constructor injection keeps dependencies explicit. The service layer owns business rules and entity/DTO conversion; `GlobalExceptionHandler` provides consistent JSON errors.

## Database setup

Install/start MySQL and create the local schema:

```sql
CREATE DATABASE employee_openapi;
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update` to create/update the practice table. Production systems should use controlled database migrations rather than relying on automatic schema changes.

## Environment variables

PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/employee_openapi?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
```

The app listens on port `8087` by default; override it with `SERVER_PORT`. Set `JPA_SHOW_SQL=true` to see generated SQL while learning. No database credentials are stored in the project.

## Run the application

From this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The app requires the local MySQL server and schema to be available. Automated tests use H2 and do not require MySQL.

## API endpoints

Base URL: `http://localhost:8087`

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/employees` | Create employee | `201 Created` with `Location` |
| GET | `/api/employees` | List a page of employees | `200 OK` |
| GET | `/api/employees/{id}` | Get employee by ID | `200 OK` |
| PUT | `/api/employees/{id}` | Replace employee details | `200 OK` |
| DELETE | `/api/employees/{id}` | Delete employee | `204 No Content` |
| GET | `/api/employees/department/{department}` | Case-insensitive department filter | `200 OK` |
| GET | `/api/employees/designation/{designation}` | Case-insensitive designation filter | `200 OK` |
| GET | `/api/employees/search?name=Asha` | Case-insensitive partial-name search | `200 OK` |
| GET | `/api/employees/salary-range?min=50000&max=100000` | Inclusive salary range | `200 OK` |

Search endpoints return the same page shape as the list endpoint. Pagination is zero-based; `size` must be from 1 to 100. `sortBy` accepts `id`, `name`, `email`, `department`, `designation`, or `salary`; `direction` accepts `asc` or `desc`.

```http
GET /api/employees?page=0&size=5&sortBy=salary&direction=desc
```

## Sample request and response

Create/update request:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": "Engineering",
  "designation": "Software Engineer",
  "salary": 92000.00
}
```

Employee response:

```json
{
  "id": 17,
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": "Engineering",
  "designation": "Software Engineer",
  "salary": 92000.00
}
```

Paged responses include `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`, `sortBy`, and `direction`.

## OpenAPI and Swagger URLs

- Swagger UI: `http://localhost:8087/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8087/v3/api-docs`

## Documentation annotations

- `@OpenAPIDefinition` / `@Info` in `OpenApiConfig` define the API title, description, version, contact, license, and local server.
- `@Tag` groups employee operations in Swagger UI.
- `@Operation` gives each route a summary, longer description, and request-body description.
- `@ApiResponse` / `@ApiResponses` explain success and error status codes and associate error responses with the `ApiError` schema.
- `@Parameter` describes path and query parameters, allowed values, examples, and whether they are required.
- `@Schema` documents DTO fields with examples and required state. Jakarta Validation annotations such as `@NotBlank`, `@Email`, `@Size`, `@NotNull`, `@DecimalMin`, and `@Digits` contribute field constraints to the generated schema.

Contact uses the reserved `example.org` domain as a placeholder; replace it with a real project support contact if publishing this API.

## Documented response codes and errors

- `200 OK`: employee read, update, and search completed.
- `201 Created`: employee created; response contains its `Location`.
- `204 No Content`: delete succeeded.
- `400 Bad Request`: invalid DTO fields, malformed values, invalid page/size/sort/direction, blank search, or reversed/negative salary bounds. Validation errors include field messages.
- `404 Not Found`: requested employee ID does not exist.
- `409 Conflict`: employee email is already in use or a database uniqueness conflict occurred.

Example validation error:

```json
{
  "timestamp": "2026-01-01T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "fieldErrors": {
    "email": "Email must be valid",
    "salary": "Salary must be positive"
  }
}
```

## Testing

Run all unit, repository, controller, integration, and OpenAPI tests:

```powershell
.\mvnw.cmd clean package
```

- **Service unit tests:** JUnit 5 and Mockito test CRUD, duplicate handling, not-found behavior, paging, and filter delegation without a database.
- **Repository tests:** `@DataJpaTest` runs real Spring Data queries against H2, checking finders, salary range, sort/page behavior, and unique email constraints.
- **Controller tests:** MockMvc verifies status codes, headers, response JSON, validation, and error mapping with a mocked service.
- **Integration tests:** `@SpringBootTest` + MockMvc + H2 exercise the actual HTTP/controller/service/repository flow and verify OpenAPI JSON generation and Swagger UI availability.

## Postman

Import `postman/Employee Management OpenAPI.postman_collection.json`. The create request captures the generated ID in `employeeId`; use it for the get, update, and delete requests. The collection also includes all search forms, paging/sorting, invalid request, invalid query, and not-found examples.

## Learning outcomes

- Build and document an API contract using OpenAPI annotations.
- Expose Jakarta Validation rules and examples in generated request schemas.
- Explain HTTP status behavior for success, validation, not-found, and conflict conditions.
- Implement derived repository searches and pageable/sorted result envelopes.
- Test implementation behavior and generated documentation through unit, repository, MVC, and integration tests.
