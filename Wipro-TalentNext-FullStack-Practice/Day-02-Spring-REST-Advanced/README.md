# Student REST Advanced

> 

## Introduction and objective

This Java 21 and Spring Boot project provides a REST API for managing student records. It builds on the Day 01 CRUD exercise with paginated results, safe sorting, partial-name search, department and marks filters, request validation, consistent API errors, and OpenAPI documentation.

## Technologies

- Java 21 and Maven
- Spring Boot 4.2.1, Spring Web MVC, Spring Data JPA
- MySQL Connector/J and MySQL
- Jakarta Bean Validation
- Springdoc OpenAPI / Swagger UI
- JUnit 5, Mockito, Spring MockMvc

## Features

- Create, read, update, and delete student records
- Page through students and sort by `studentName`, `marks`, or `studentId`
- Search names using case-insensitive partial matching
- Filter by department and inclusive marks range
- JPQL queries for name search, department filtering, marks range, and marks threshold
- Validate student data, paging and sorting inputs, and marks ranges
- Consistent JSON errors, including 400, 404, 409, and sanitized database errors
- OpenAPI documentation and an importable Postman collection

## Architecture

```text
src/main/java/com/example/studentrestadvanced/
|-- config/       OpenAPI metadata
|-- controller/   HTTP routes and request parameter checks
|-- dto/          Validated request/response and page response models
|-- exception/    API error model, domain exceptions, global handler
|-- model/        JPA Student entity
|-- repository/   Spring Data repository and JPQL queries
|-- service/      Student operations and entity/DTO conversion
`-- StudentRestAdvancedApplication.java
```

## Database setup

Install/start MySQL and create the schema once:

```sql
CREATE DATABASE student_rest_advanced;
```

The application uses `spring.jpa.hibernate.ddl-auto=update` to create/update the `students` table. Set credentials in your terminal environment; no password is stored in this project.

PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/student_rest_advanced"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
```

Environment variables:

| Variable | Default / purpose |
|---|---|
| `DB_URL` | Defaults to `jdbc:mysql://localhost:3306/student_rest_advanced` |
| `DB_USERNAME` | Defaults to `root` |
| `DB_PASSWORD` | Required; supply your local MySQL password |

## Run the application

From the project directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Or from the workspace root:

```powershell
.\Day-02-Spring-REST-Advanced\student-rest-advanced\mvnw.cmd -f .\Day-02-Spring-REST-Advanced\student-rest-advanced\pom.xml spring-boot:run
```

The server listens on `http://localhost:8081`.

## API endpoints

All student routes start with `/students`. JSON request bodies use `Content-Type: application/json`.

| Method | Path | Purpose | Success |
|---|---|---|---|
| `POST` | `/students` | Create a student | `201 Created` with `Location` |
| `GET` | `/students?page=0&size=5` | List students | `200 OK`, page metadata and content |
| `GET` | `/students/{studentId}` | Retrieve by ID | `200 OK` |
| `PUT` | `/students/{studentId}` | Replace student fields | `200 OK` |
| `DELETE` | `/students/{studentId}` | Delete by ID | `204 No Content` |
| `GET` | `/students/search?name=Lakshmi` | Case-insensitive partial name search | `200 OK` |
| `GET` | `/students/department/CSE` | Filter department, case-insensitive | `200 OK` |
| `GET` | `/students/marks?min=60&max=90` | Inclusive marks range | `200 OK` |
| `GET` | `/students/marks/above?value=75` | Find marks at or above threshold | `200 OK` |

### Pagination and sorting

`page` is zero-based; `size` must be from 1 to 100. `sortBy` accepts only `studentName`, `marks`, or `studentId`; `direction` accepts `asc` or `desc`.

```http
GET /students?page=0&size=5&sortBy=marks&direction=desc
```

Example response:

```json
{
  "content": [
    {
      "studentId": 1,
      "studentName": "Lakshmi Rao",
      "department": "CSE",
      "email": "lakshmi@example.com",
      "marks": 89.50
    }
  ],
  "page": 0,
  "size": 5,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true,
  "sortBy": "marks",
  "direction": "desc"
}
```

### Create or update request

```json
{
  "studentName": "Lakshmi Rao",
  "department": "CSE",
  "email": "lakshmi@example.com",
  "marks": 89.50
}
```

Names, departments, and emails are required; the email must be valid; marks must be between 0 and 100 inclusive. Email addresses must be unique.

Example error response (`400 Bad Request`):

```json
{
  "timestamp": "2026-12-29T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "fieldErrors": {
    "email": "Email must be valid",
    "marks": "Marks cannot be greater than 100"
  }
}
```

Other common errors are `404 Not Found` for an unknown student and `409 Conflict` for a duplicate email. Invalid paging, sorting, input, and marks ranges return `400 Bad Request`.

## Swagger / OpenAPI

With the application running, open:

- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

The controller documents operation summaries, parameters, and response codes, including 200, 201, 204, 400, 404, and 409 where applicable.

## Verification results

The following checks were executed against the local project:

- `mvnw.cmd package` completed successfully; 10 automated tests passed with no failures.
- The running application responded on port 8081.
- Swagger UI returned HTTP 200 and `/v3/api-docs` returned HTTP 200. The OpenAPI document included the documented list, create, and delete response codes.
- Live requests returned the expected CRUD statuses: create 201, get 200, update 200, and delete 204. They exercised paginated results and all six sort-field/direction combinations (`studentName`, `marks`, `studentId`; ascending and descending).
- Partial-name search, case-insensitive department filtering, inclusive marks-range filtering, and the marks-threshold query each returned the expected temporary probe records.
- Live error requests returned 400 for invalid student input, invalid sort, and reversed marks range, and 404 for an unknown student ID.
- The temporary live-test student was deleted after the checks. The successful JPA-backed create/read/update/delete and query requests verified the configured application datasource was reachable during the run.

These are local execution results, not a claim that the Postman collection itself was run.

## Postman

Import [`postman/Student REST Advanced.postman_collection.json`](./postman/Student%20REST%20Advanced.postman_collection.json). Set the collection's `studentId` variable to an ID returned from the create request. The collection includes CRUD, paging, sorting, search, filters, invalid ID, and invalid body examples.

## Automated tests

Run the focused Maven test suite:

```powershell
.\mvnw.cmd test
```

The tests cover the service operations, not-found behavior, pagination metadata, query delegation, controller responses, request validation, and invalid paging/sorting/ranges. They use mocked repositories/services and do not require a live MySQL database.

## Learning outcomes

- Organize code into controller, service, repository, DTO, entity, config, and exception layers.
- Use Spring Data paging/sorting and JPQL queries.
- Validate both JSON input and query parameters.
- Return appropriate HTTP status codes and consistent error response shapes.
- Document and exercise REST endpoints with Swagger UI and Postman.
