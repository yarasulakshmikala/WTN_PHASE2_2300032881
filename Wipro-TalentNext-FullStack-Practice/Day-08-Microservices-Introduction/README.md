# Employee and Department Microservices System

A beginner-friendly example of two independently deployable Spring Boot services. Department Service owns department data. Employee Service owns employee data and communicates with Department Service over HTTP using Spring `WebClient`; it never reads the other service's database.

## Architecture

```text
Postman / API client
       |                         |
       v                         v
Department Service           Employee Service
localhost:8081               localhost:8082
department_db                employee_db
                                  |
                                  | HTTP GET /api/departments/{id}
                                  v
                           Department Service
```

In a monolith, modules commonly share a process and database. These microservices run as separate applications, own their data, expose APIs, and collaborate through a network call. Employee records keep `departmentId` as an ordinary value, not as a JPA relationship or database foreign key. This avoids direct cross-service database coupling.

## Technology

- Java 21 and Maven
- Spring Boot 4, Spring MVC, Spring Data JPA, Jakarta Validation
- Spring `WebClient` for HTTP service-to-service communication
- MySQL for local development; independent H2 databases for tests
- Springdoc OpenAPI / Swagger UI
- JUnit 5, Mockito, MockMvc

## Project structure

```text
Day-08-Microservices-Introduction/
|-- department-service/       # Independent Maven/Spring Boot application
|   |-- pom.xml
|   `-- src/main/java/com/example/departmentservice/
|-- employee-service/         # Independent Maven/Spring Boot application
|   |-- pom.xml
|   `-- src/main/java/com/example/employeeservice/
|       |-- client/           # DepartmentClient uses HTTP; no repository sharing
|       |-- config/
|       |-- controller/
|       |-- dto/
|       |-- entity/
|       |-- exception/
|       |-- repository/
|       `-- service/
|-- postman/                  # Requests spanning both services
`-- README.md
```

## Service responsibilities and ports

| Service | Default port | Owns | Swagger UI |
|---|---:|---|---|
| Department Service | 8081 | Department records | `http://localhost:8081/swagger-ui.html` |
| Employee Service | 8082 | Employee records | `http://localhost:8082/swagger-ui.html` |

Both apps are runnable independently and use separate Maven builds, properties, and databases. Employee Service expects Department Service at `http://localhost:8081` by default; change `DEPARTMENT_SERVICE_URL` if it is hosted elsewhere.

## Database setup

Create two separate schemas in MySQL:

```sql
CREATE DATABASE department_db;
CREATE DATABASE employee_db;
```

Set the connection settings in the environment. The variable names are shared, but each service process receives a different `DB_URL` so it uses its own schema. No credentials are committed or defaulted in application configuration.

PowerShell example for Department Service:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/department_db"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
cd D:\Wipro-TalentNext-FullStack-Practice\Day-08-Microservices-Introduction\department-service
.\mvnw.cmd spring-boot:run
```

In another PowerShell window, run Employee Service with its own DB URL:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/employee_db"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
$env:DEPARTMENT_SERVICE_URL = "http://localhost:8081"
cd D:\Wipro-TalentNext-FullStack-Practice\Day-08-Microservices-Introduction\employee-service
.\mvnw.cmd spring-boot:run
```

`SERVER_PORT` can override either service's port. `spring.jpa.hibernate.ddl-auto=update` is convenient for this practice project; use reviewed schema migrations for production.

## API endpoints

### Department Service (`http://localhost:8081`)

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/departments` | Create department (201) |
| GET | `/api/departments` | List departments |
| GET | `/api/departments/{id}` | Get department |
| PUT | `/api/departments/{id}` | Replace department fields |
| DELETE | `/api/departments/{id}` | Delete department (204) |

Example create request:

```json
{
  "departmentName": "Engineering",
  "departmentCode": "ENG",
  "location": "Chennai"
}
```

### Employee Service (`http://localhost:8082`)

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/employees` | Validate the department over HTTP, then create employee (201) |
| GET | `/api/employees` | List employees |
| GET | `/api/employees/{id}` | Get employee |
| PUT | `/api/employees/{id}` | Validate department, then update employee |
| DELETE | `/api/employees/{id}` | Delete employee (204) |
| GET | `/api/employees/department/{departmentId}` | List employees by department ID |
| GET | `/api/employees/{id}/details` | Combine employee data with Department Service response |

Example employee request:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "departmentId": 1,
  "designation": "Developer",
  "salary": 85000
}
```

Example employee details response:

```json
{
  "employee": {
    "id": 1,
    "name": "Asha Rao",
    "email": "asha@example.com",
    "departmentId": 1,
    "designation": "Developer",
    "salary": 85000
  },
  "department": {
    "id": 1,
    "departmentName": "Engineering",
    "departmentCode": "ENG",
    "location": "Chennai"
  }
}
```

Invalid input returns 400, an unknown employee or department returns 404, a duplicate department/email returns 409, and an unavailable Department Service returns 503. Employee writes validate the department before persisting, so an unavailable dependency fails visibly instead of silently saving invalid data. The HTTP client has a short bounded wait.

## How service communication works

`DepartmentClient` in Employee Service sends `GET /api/departments/{id}` via `WebClient`. The same call validates `departmentId` on employee create/update and fetches department information for `/details`. Department Service's 404 is mapped to a meaningful 404 from Employee Service; connection/response failures are mapped to 503. This is a REST client boundary: only DTOs cross the service boundary, not JPA entities or repositories.

## Tests

Both apps use test-only H2 configuration; running tests does not require MySQL or either service to be running.

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-08-Microservices-Introduction\department-service
.\mvnw.cmd clean package

cd D:\Wipro-TalentNext-FullStack-Practice\Day-08-Microservices-Introduction\employee-service
.\mvnw.cmd clean package
```

Department Service tests exercise its repository, CRUD API, and validation. Employee Service tests cover repository queries, service rules, API validation/CRUD, and actual HTTP responses from a small local test HTTP server, including unknown department and connection failure. No live MySQL or inter-process service verification is implied by these automated tests.

## Postman

Import `postman/Employee and Department Microservices.postman_collection.json`. Set collection variables `departmentBaseUrl` (`http://localhost:8081`) and `employeeBaseUrl` (`http://localhost:8082`). Create a department first; copy the returned ID into `departmentId`, then create an employee. The collection covers the department CRUD endpoints, employee CRUD/search/details, and invalid department handling.

## Learning outcomes

- Separate service ownership and independent Spring Boot/Maven configuration
- HTTP APIs as service contracts and DTO boundaries
- Why a microservice should not query another service's database
- Synchronous service communication using `WebClient`
- Validation, error translation, and dependency-failure handling
- Isolated H2 tests for persistence and API behavior
