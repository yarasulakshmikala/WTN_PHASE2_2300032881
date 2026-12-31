# Employee and Department Microservices with Eureka

This practice project contains three independent Spring Boot applications: a Eureka registry, Department Service, and Employee Service. Both business services register with Eureka. Employee Service finds Department Service through Eureka and Spring Cloud LoadBalancer instead of a fixed host or port.

## Architecture

```text
                         +----------------------+
                         | Eureka Server :8761  |
                         | Service registry     |
                         +----------+-----------+
                                    ^
                     register + discover
                         /          \
                        /            \
      +----------------------+  +----------------------+
      | Department Service   |  | Employee Service     |
      | :8081 / department_db|  | :8082 / employee_db  |
      +----------------------+  +----------+-----------+
                                            |
                         WebClient + Spring Cloud LoadBalancer
                             http://department-service
```

In a monolith, feature areas generally run in one application and may share a database. Here each service owns its database and REST API. Employee Service stores a `departmentId` value, not a JPA relationship to Department Service's database. It resolves department data over HTTP. Eureka maintains service names and current instances; LoadBalancer selects an available registered instance for the logical service name.

## Technologies and version compatibility

- Java 21, Maven, Spring Boot **4.2.1**
- Spring Cloud **2026.0.1** (Eureka Server/Client and Spring Cloud LoadBalancer)
- Spring MVC, Spring Data JPA, Jakarta Validation, WebClient
- MySQL for local development; H2 for automated tests
- Springdoc OpenAPI / Swagger UI
- JUnit 5, Mockito, MockMvc

Spring Cloud's official [2026.0 release notes](https://github.com/spring-cloud/spring-cloud-release/wiki/Spring-Cloud-2026.0-Release-Notes) state that 2026.0 is based on Spring Boot 4.2.0. The official [Spring Cloud project page](https://spring.io/projects/spring-cloud) documents using its release-train BOM to align Cloud dependencies with Boot. This project uses its 2026.0.1 service release with Boot 4.2.1.

## Project structure

```text
Day-09-Eureka-Service-Discovery/
|-- eureka-server/       # Standalone registry, port 8761
|-- department-service/  # Department REST API and its own database, port 8081
|-- employee-service/    # Employee REST API and its own database, port 8082
|-- postman/             # One collection for all APIs
`-- README.md
```

Each application has its own `pom.xml`, Maven Wrapper, `application.properties`, main class, and build/test lifecycle.

## Prerequisites

- JDK 21
- MySQL Server for local database-backed runs
- Three terminals to run all services concurrently

## MySQL database setup

Create one schema per data-owning service:

```sql
CREATE DATABASE department_db;
CREATE DATABASE employee_db;
```

No database credentials or local URLs are embedded in properties. Provide the common environment variables separately to each service process. `DB_URL` points to that service's own schema.

## Environment variables

Required by Department and Employee Services:

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/department_db` for Department Service, or `jdbc:mysql://localhost:3306/employee_db` for Employee Service |
| `DB_USERNAME` | Your MySQL user |
| `DB_PASSWORD` | Your MySQL password |

Optional:

| Variable | Default | Purpose |
|---|---|---|
| `SERVER_PORT` | 8761, 8081, or 8082 depending on the app | Override the app's HTTP port |
| `EUREKA_SERVER_URL` | `http://localhost:8761/eureka/` | Eureka registry URL |
| `DEPARTMENT_SERVICE_NAME` | `department-service` | Logical Eureka service ID Employee Service calls; not a host or port |

## Start the services

Start the registry first. In PowerShell terminal 1:

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\eureka-server
.\mvnw.cmd spring-boot:run
```

Start Department Service after setting its database configuration in terminal 2:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/department_db"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\department-service
.\mvnw.cmd spring-boot:run
```

Start Employee Service in terminal 3 with its separate database:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/employee_db"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
$env:EUREKA_SERVER_URL = "http://localhost:8761/eureka/"
cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\employee-service
.\mvnw.cmd spring-boot:run
```

Wait for both clients to register. Registration and discovery are asynchronous; the first lookup can take a short time after application startup.

## Eureka dashboard and Swagger

- Eureka dashboard: `http://localhost:8761`
- Department Swagger UI: `http://localhost:8081/swagger-ui.html`
- Department OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Employee Swagger UI: `http://localhost:8082/swagger-ui.html`
- Employee OpenAPI JSON: `http://localhost:8082/v3/api-docs`

The Eureka dashboard should show `DEPARTMENT-SERVICE` and `EMPLOYEE-SERVICE` after registration.

## REST APIs

### Department Service — `http://localhost:8081`

| Method | Path | Result |
|---|---|---|
| POST | `/api/departments` | Create department; 201 |
| GET | `/api/departments` | List departments; 200 |
| GET | `/api/departments/{id}` | Get by ID; 200 or 404 |
| PUT | `/api/departments/{id}` | Update; 200 or 404 |
| DELETE | `/api/departments/{id}` | Delete; 204 or 404 |

Example request:

```json
{
  "name": "Engineering",
  "description": "Builds and maintains products"
}
```

### Employee Service — `http://localhost:8082`

| Method | Path | Result |
|---|---|---|
| POST | `/api/employees` | Check department through Eureka, create employee; 201 |
| GET | `/api/employees` | List employees; 200 |
| GET | `/api/employees/{id}` | Get by ID; 200 or 404 |
| PUT | `/api/employees/{id}` | Check department, update; 200, 404, or 503 |
| DELETE | `/api/employees/{id}` | Delete; 204 or 404 |
| GET | `/api/employees/department/{departmentId}` | Search by department ID; 200 |
| GET | `/api/employees/{id}/details` | Combine employee with discovered department; 200, 404, or 503 |

Example request:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "designation": "Developer",
  "salary": 85000,
  "departmentId": 1
}
```

`departmentId` must refer to a department returned by Department Service. Employee Service calls `http://department-service/api/departments/{id}` using its `@LoadBalanced WebClient.Builder`; Eureka resolves the service ID to a registered instance. A missing department returns 404. If no instance can be reached/discovered, Employee Service returns 503. Invalid request fields return 400, and duplicate employee emails return 409.

## Postman

Import `postman/Employee and Department Eureka.postman_collection.json`. Set `departmentBaseUrl` and `employeeBaseUrl` if needed. Create a department first, then set the collection's `departmentId` to its response ID before creating or looking up employees. The collection includes CRUD, department search, employee details, invalid input, and missing department examples.

## Automated tests

Run each app's full clean package/tests independently:

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\eureka-server
.\mvnw.cmd clean package

cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\department-service
.\mvnw.cmd clean package

cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\employee-service
.\mvnw.cmd clean package
```

Tests use isolated H2 databases. Department Service tests cover CRUD, validation, and JPA persistence. Employee Service tests cover CRUD/search, validation, department lookup behavior, HTTP client response mapping, missing department, and connection failure. Eureka Server has a context/configuration test. These automated tests do not require MySQL or live service registration.

## Troubleshooting

- **No Eureka dashboard:** start Eureka Server first and confirm `EUREKA_SERVER_URL` ends in `/eureka/`.
- **Client absent from registry:** check app `spring.application.name`, registry URL, port availability, and wait for initial registration.
- **Department lookup returns 503:** verify Department Service is running and registered as `DEPARTMENT-SERVICE`; check that `DEPARTMENT_SERVICE_NAME` matches its application name.
- **Database connection error:** create the relevant schema and set all three `DB_*` environment variables in that service's terminal.
- **Port already in use:** set `SERVER_PORT` to a free port; update the API URL used by clients/Postman as appropriate.
- **Build cannot download dependencies:** verify Maven Wrapper can reach Maven Central.

## Expected results and limits of verification

With all three services running and configured, the dashboard lists both services; Department requests persist department data; Employee create verifies its department through Eureka; employee details returns employee and department JSON. The automated test suite runs locally against H2 and test HTTP endpoints. Live MySQL, Eureka registration, and three-process interservice communication require the manual setup above and are not represented as verified by the unit/package tests.
