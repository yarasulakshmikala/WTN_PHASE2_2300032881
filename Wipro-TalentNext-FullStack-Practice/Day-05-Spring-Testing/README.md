# Employee Management REST API — Testing and Quality Assurance

A Java 21 Spring Boot REST API for employee records, built to teach testing at multiple layers. The project includes CRUD and search APIs, validated DTOs, consistent error responses, H2 repository tests, Mockito unit tests, MockMvc controller tests, full Spring Boot integration tests, and a JaCoCo coverage report.

## Technologies

- Java 21 and Maven
- Spring Boot 4.2.1, Spring Web MVC, Spring Data JPA
- Hibernate and MySQL Connector/J for local application runs
- H2 for isolated automated database tests
- Jakarta Bean Validation
- JUnit 5, Mockito, Spring Boot Test, and MockMvc
- JaCoCo for line/branch coverage reporting
- Springdoc OpenAPI / Swagger UI

## Project structure

```text
src/
|-- main/
|   |-- java/com/example/employeetesting/
|   |   |-- config/        OpenAPI metadata and application-wide configuration
|   |   |-- controller/    REST endpoints and HTTP status mapping
|   |   |-- dto/           Validated requests and response records
|   |   |-- entity/        JPA Employee entity
|   |   |-- exception/     Domain errors and global exception advice
|   |   |-- repository/    JpaRepository and derived finder methods
|   |   |-- service/       Business rules and transactional operations
|   |   `-- EmployeeTestingApplication.java
|   `-- resources/application.properties
`-- test/java/com/example/employeetesting/
    |-- controller/        Isolated MockMvc controller tests
    |-- integration/       Full application and H2 HTTP workflow tests
    |-- repository/        H2-backed @DataJpaTest tests
    `-- service/           JUnit/Mockito service unit tests
postman/Employee Management Testing API.postman_collection.json
```

## Database setup

For a local MySQL run, create the schema:

```sql
CREATE DATABASE employee_testing;
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update` to create/update the practice table. Production systems should use versioned schema migrations instead.

## Environment variables

PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/employee_testing?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
```

No database password is stored in this project. The default server port is `8085` and can be overridden with `SERVER_PORT`. `JPA_SHOW_SQL=true` enables SQL logging for learning.

## Run the application

From this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The application expects a reachable MySQL server and the schema above. Tests use an isolated H2 database and do not require MySQL.

## API endpoints

Base URL: `http://localhost:8085`

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/employees` | Create employee | `201 Created` |
| GET | `/api/employees` | List employees | `200 OK` |
| GET | `/api/employees/{id}` | Find by ID | `200 OK` |
| PUT | `/api/employees/{id}` | Replace employee details | `200 OK` |
| DELETE | `/api/employees/{id}` | Delete employee | `204 No Content` |
| GET | `/api/employees/department/{department}` | Case-insensitive department search | `200 OK` |
| GET | `/api/employees/designation/{designation}` | Case-insensitive designation search | `200 OK` |
| GET | `/api/employees/salary/above?value=80000` | Salary strictly above threshold | `200 OK` |

Invalid input returns `400 Bad Request`, an unknown employee returns `404 Not Found`, and an existing email returns `409 Conflict`. Search endpoints return an empty JSON array when nothing matches.

### Sample create request

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": "Engineering",
  "salary": 92000.00,
  "designation": "Developer"
}
```

### Sample response

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": "Engineering",
  "salary": 92000.00,
  "designation": "Developer"
}
```

Validation requires a nonblank name, department, and designation; a valid email address; and a nonnegative salary with at most two decimal places. Email addresses must be unique.

## Testing strategy

Run all tests and create the packaged application:

```powershell
.\mvnw.cmd clean package
```

This lifecycle runs test compilation, all automated tests, package creation, and the JaCoCo report. The resulting executable archive is under `target/`.

### Unit tests vs. integration tests

- **Unit tests** isolate one class. `EmployeeServiceTest` uses Mockito to replace the repository, so it checks service rules without starting Spring or a database.
- **Repository tests** use `@DataJpaTest` and H2. Hibernate builds the schema and tests exercise actual derived query methods, persistence, unique constraints, and deletion.
- **Controller tests** use MockMvc with a mocked service. They verify HTTP methods, JSON fields, request validation, response codes, and exception mapping without touching a database.
- **Integration tests** use `@SpringBootTest`, MockMvc, the real service/repository beans, and an isolated H2 database. They verify complete HTTP-to-database create, update, delete, search, validation, and error flows.

### JUnit 5, Mockito, and MockMvc

- **JUnit 5** provides readable test methods and assertions.
- **Mockito** creates controlled repository/service doubles (`mock`, `when`, `verify`) for fast isolated tests.
- **MockMvc** sends HTTP-like requests into Spring MVC without opening a network port. It can assert status codes, headers, and JSON response paths.
- **H2** provides a separate in-memory database for repository and integration tests; test records disappear with the test database.

### JaCoCo coverage

`jacoco-maven-plugin` attaches its agent during tests and writes an HTML report during `package`. Open:

```text
target/site/jacoco/index.html
```

Coverage is evidence about which lines/branches ran, not proof that the tests are meaningful. Review the report alongside the assertions; business behaviors and error cases are tested intentionally rather than adding tests only to inflate a percentage.

## Swagger / OpenAPI

With the application running:

- Swagger UI: `http://localhost:8085/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8085/v3/api-docs`

## Postman

Import `postman/Employee Management Testing API.postman_collection.json`. The create request saves its returned ID into the `employeeId` collection variable; use it for get, update, and delete requests.

## Learning outcomes

- Design a layered REST API using controllers, services, repositories, entities, and DTOs.
- Derive database queries from Spring Data repository method names.
- Validate requests and map business errors to stable HTTP responses.
- Use JUnit/Mockito, MockMvc, `@DataJpaTest`, and `@SpringBootTest` for complementary test scopes.
- Measure meaningful code execution with JaCoCo and understand the limits of coverage percentages.
