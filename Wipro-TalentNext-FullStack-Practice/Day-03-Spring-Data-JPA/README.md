# Student Management API — Spring Data JPA

A Java 21 and Spring Boot REST API for managing student records. It demonstrates how Spring Data JPA maps Java objects to relational database rows, derives queries from repository method names, and provides CRUD, paging, and sorting without hand-written SQL for ordinary operations.

## Technologies

- Java 21 and Maven
- Spring Boot 4.2.1 and Spring Web MVC
- Spring Data JPA / Hibernate
- MySQL Connector/J
- Jakarta Bean Validation
- Springdoc OpenAPI / Swagger UI
- JUnit 5, Mockito, and H2 for database-backed repository tests

## Project structure

```text
src/
|-- main/
|   |-- java/com/example/studentdatajpa/
|   |   |-- controller/   HTTP routes and request parsing
|   |   |-- dto/          Validated request, response, and page shapes
|   |   |-- entity/       JPA Student mapped to the students table
|   |   |-- exception/    Domain exceptions and consistent API errors
|   |   |-- repository/   JpaRepository and derived finder methods
|   |   |-- service/      Business logic and entity/DTO conversion
|   |   `-- StudentDataJpaApplication.java
|   `-- resources/application.properties
`-- test/java/com/example/studentdatajpa/service/
    `-- StudentServiceTest.java
postman/Student Management JPA API.postman_collection.json
```

## Database setup

Install and start MySQL, then create the database:

```sql
CREATE DATABASE student_data_jpa;
```

The application creates/updates the `students` table using Hibernate's `ddl-auto=update`. This is convenient for practice; production applications generally use managed schema migration tools.

## Environment variables

The app reads the connection URL, username, and password from the environment. Defaults are provided for a local MySQL server; set a local password rather than storing credentials in source.

PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/student_data_jpa?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
```

Optional: set `SERVER_PORT` (default `8083`) or `JPA_SHOW_SQL=true` to see generated SQL while learning.

## Run the project

From this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Run tests and package:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

The application expects the MySQL server and database to be available at startup. Unit tests use mocked repositories and do not require MySQL.

## API endpoints

Base URL: `http://localhost:8083/api/students`

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/students` | Create student | `201 Created` with `Location` |
| GET | `/api/students` | List students | `200 OK`, paged response |
| GET | `/api/students/{id}` | Get one student | `200 OK` |
| PUT | `/api/students/{id}` | Replace student fields | `200 OK` |
| DELETE | `/api/students/{id}` | Delete student | `204 No Content` |
| GET | `/api/students/department/{department}` | Match a department, case-insensitive | `200 OK` |
| GET | `/api/students/search?name=Asha` | Case-insensitive partial name search | `200 OK` |
| GET | `/api/students/marks/above?value=75` | Marks strictly greater than value | `200 OK` |

Paging is zero-based; `size` must be 1–100. `sortBy` accepts `id`, `name`, `email`, `department`, or `marks`; `direction` accepts `asc` or `desc`.

```http
GET /api/students?page=0&size=5&sortBy=marks&direction=desc
```

### Create/update request

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": "CSE",
  "marks": 89.50
}
```

Name, email, and department are required; the email must be valid and unique, and marks must be between 0 and 100 inclusive. An example student response:

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": "CSE",
  "marks": 89.50
}
```

A paged response contains `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`, `sortBy`, and `direction`. Validation failures return `400`; unknown IDs return `404`; duplicate email conflicts return `409`. Error bodies include a timestamp, status, message, and optional per-field validation messages.

## Swagger / OpenAPI

Start the app and visit:

- Swagger UI: `http://localhost:8083/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8083/v3/api-docs`

## Postman

Import `postman/Student Management JPA API.postman_collection.json`. The create request saves its returned ID into the collection variable `studentId`; use it for the get, update, and delete requests. The validation example intentionally returns `400`.

## Spring Data JPA concepts in this project

- **Entity:** `Student` is a Java class marked `@Entity`. JPA maps it to the `students` table; `@Id` and `@GeneratedValue` let the database generate each student ID.
- **Repository:** `StudentRepository extends JpaRepository<Student, Long>`. Spring Data supplies save, lookup, list, and delete operations without needing an implementation class.
- **Derived queries:** Spring parses names such as `findByDepartmentIgnoreCase`, `findByNameContainingIgnoreCase`, and `findByMarksGreaterThan` to create the database queries. `IgnoreCase`, `Containing`, and `GreaterThan` describe their conditions.
- **Paging and sorting:** `Pageable` tells JPA which slice and order to fetch. `Page` includes both the current content and total-result metadata, so the API can expose navigation data.
- **Entity vs. DTO:** Controllers accept a validated `StudentRequest` and return `StudentResponse` rather than exposing the persistence entity. The service translates between them.
- **Validation and transactions:** Jakarta validation rejects malformed requests before saving. `@Transactional` groups service operations into a database transaction; read operations are marked read-only.
- **Schema and credentials:** datasource values are configured externally. Hibernate's `ddl-auto=update` is for this learning project and not a substitute for production migrations.

## Concepts learned

- Organizing a REST application into controller, service, repository, entity, DTO, and exception layers.
- Mapping entities and generated IDs with JPA annotations.
- Using `JpaRepository` and deriving common database queries from method names.
- Handling full CRUD with meaningful HTTP status codes.
- Adding input validation, duplicate checks, and structured error responses.
- Returning sorted, paginated results and documenting endpoints with OpenAPI.
