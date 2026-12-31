# Student Management Microservices Application

A backend-only Wipro TalentNext capstone demonstrating a student registration, course management, and marks management system built as independent Spring Boot services. There is no frontend.

## Objectives

- Implement REST CRUD APIs backed by separate MySQL databases.
- Register/discover services with Eureka and route client traffic through Spring Cloud Gateway.
- Publish JSON domain events to Kafka and consume student-registration events asynchronously.
- Use Resilience4j retry and circuit breakers around service-to-service lookups.
- Document API operations and validate behavior with automated tests that do not need live infrastructure.

## Architecture

```mermaid
flowchart TD
    Client[Client / Postman] --> Gateway[API Gateway :8080]
    Gateway --> Eureka[Eureka :8761]
    Eureka --> Student[Student Service :8081]
    Eureka --> Course[Course Service :8082]
    Eureka --> Marks[Marks Service :8083]
    Student --> StudentDB[(student_db)]
    Course --> CourseDB[(course_db)]
    Marks --> MarksDB[(marks_db)]
    Student -->|student-registered| Kafka[(Kafka)]
    Course -->|course-created / student-enrolled| Kafka
    Marks -->|marks-recorded| Kafka
    Kafka -->|student-registered + DLT| Course
    Course -->|REST with Circuit Breaker| Student
    Marks -->|REST with Retry / Circuit Breaker| Student
    Marks -->|REST with Retry / Circuit Breaker| Course
```

Editable standalone Mermaid source: [architecture-diagram/architecture.mmd](architecture-diagram/architecture.mmd).

## Technology

- Java 21, Maven Wrapper, Spring Boot 3.4.5, Spring Cloud 2024.0.1
- Spring Web, Spring Data JPA, Bean Validation, Spring Kafka
- Eureka Server/Client, Spring Cloud Gateway, Spring Cloud LoadBalancer
- Resilience4j 2.2.0, MySQL 8.4, Apache Kafka 3.9.0
- Springdoc OpenAPI 2.8.6, JUnit 5, Mockito, H2

## Project layout

```text
Day-14-Backend-Mini-Project/
|-- shared-contracts/       Shared Kafka event DTOs
|-- eureka-server/          Service registry on 8761
|-- student-service/        Student API and student_db on 8081
|-- course-service/         Course/enrollment API and course_db on 8082
|-- marks-service/          Marks API and marks_db on 8083
|-- api-gateway/            Discovery-backed routes on 8080
|-- database-scripts/       Schema grants and optional sample SQL
|-- architecture-diagram/   Mermaid architecture source
|-- postman/                Collection and local environment
|-- docker-compose.yml
|-- pom.xml
|-- README.md
```

## Services and API endpoints

Use the gateway base URL `http://localhost:8080`; each service can also be called directly at the port shown.

| Service | Method | Path | Purpose |
|---|---|---|---|
| Students | POST | `/api/students` | Register a student and publish `student-registered` |
| Students | GET | `/api/students` | List students; optional `name`, `email`, `department` filters |
| Students | GET | `/api/students/{id}` | Retrieve a student |
| Students | PUT | `/api/students/{id}` | Update a student |
| Students | DELETE | `/api/students/{id}` | Delete a student |
| Courses | POST | `/api/courses` | Create course and publish `course-created` |
| Courses | GET | `/api/courses` | List courses |
| Courses | GET | `/api/courses/{id}` | Retrieve a course |
| Courses | PUT | `/api/courses/{id}` | Update a course |
| Courses | DELETE | `/api/courses/{id}` | Delete a course and its enrollments |
| Courses | POST | `/api/courses/{id}/enrollments` | Validate student, then enroll |
| Courses | GET | `/api/courses/{id}/enrollments` | List course enrollments |
| Marks | POST | `/api/marks` | Validate student/course, record marks, publish event |
| Marks | GET | `/api/marks/student/{studentId}` | List marks for a student |
| Marks | GET | `/api/marks/course/{courseId}` | List marks for a course |
| Marks | GET | `/api/marks/student/{studentId}/summary` | Totals, percentage, and overall grade |
| Marks | PUT | `/api/marks/{id}` | Update obtained/maximum marks |
| Marks | DELETE | `/api/marks/{id}` | Delete a marks record |
| All services | GET | `/actuator/health` | Spring Boot health endpoint |

Student, Course, and Marks APIs are also listed in their Swagger UI:

- `http://localhost:8081/swagger-ui/index.html`
- `http://localhost:8082/swagger-ui/index.html`
- `http://localhost:8083/swagger-ui/index.html`

OpenAPI JSON is available at each service's `/v3/api-docs`. Gateway discovery routes are `/api/students/**`, `/api/courses/**`, and `/api/marks/**`.

### Example requests

Register a student:

```http
POST http://localhost:8080/api/students
Content-Type: application/json
```

```json
{
  "name": "Asha Rao",
  "email": "asha.rao@example.test",
  "department": "Computer Science",
  "phone": "555-0101",
  "dateOfBirth": "2002-05-14"
}
```

Create a course:

```json
{
  "courseName": "Distributed Systems",
  "courseCode": "CS204",
  "description": "Service-based application design",
  "credits": 4
}
```

Enroll student `1` into course `1`:

```json
{ "studentId": 1 }
```

Record marks:

```json
{
  "studentId": 1,
  "courseId": 1,
  "subject": "Event-driven systems",
  "marksObtained": 92,
  "maximumMarks": 100
}
```

Create operations return `201 Created`; reads and updates return `200 OK`; deletes return `204 No Content`. Validation errors are `400`, missing resources are `404`, duplicate student/course/enrollment constraints are `409` where applicable, and unavailable downstream services return `503`. Error responses include `timestamp`, `status`, `error`, `message`, `path`, and field-level `validationErrors`.

## Database setup

Docker Compose provisions `student_db`, `course_db`, and `marks_db` in MySQL. The database user is supplied through environment variables; no credentials are committed. Hibernate creates/updates service tables on startup (`ddl-auto: update`). The optional `database-scripts/sample-data.sql` can be executed after the services have started once.

Do not use the example passwords as real credentials. Copy `.env.example` to `.env`, replace both password values with local-only values, and keep `.env` untracked:

```powershell
Copy-Item .env.example .env
# Edit .env before startup.
```

`MYSQL_HOST_PORT` defaults to `3307` so an existing local MySQL on `3306` does not collide. Containers communicate with MySQL on its internal port `3306`.

## Start the full stack with Docker Compose

Prerequisites: Docker Desktop with Compose v2 and Java 21. Package the services with the included Maven Wrapper before building the small runtime images:

```powershell
Copy-Item .env.example .env
# Edit .env; then from this folder:
.\mvnw.cmd -DskipTests package
docker compose config
docker compose up -d --build
docker compose ps
```

Compose starts MySQL, Kafka, and Eureka together, waits for MySQL and Kafka health before starting the applications, then starts Course/Marks/Gateway after their declared service dependencies. Check service registration at `http://localhost:8761`. Direct health endpoints are `http://localhost:8081/actuator/health` through `http://localhost:8083/actuator/health`; Gateway is on port `8080`.

Stop containers without deleting persistent local database or Kafka volumes:

```powershell
docker compose down
```

Use `docker compose down -v` only when intentionally deleting the persisted local data.

## Run applications outside Compose

Start MySQL, Kafka, and Eureka separately, set `DB_USERNAME`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`, `KAFKA_BOOTSTRAP_SERVERS`, and `EUREKA_SERVER_URL`, then run each app from the project root:

```powershell
.\mvnw.cmd -pl eureka-server spring-boot:run
.\mvnw.cmd -pl student-service spring-boot:run
.\mvnw.cmd -pl course-service spring-boot:run
.\mvnw.cmd -pl marks-service spring-boot:run
.\mvnw.cmd -pl api-gateway spring-boot:run
```

Open a separate PowerShell terminal for each process. For local Kafka, use `KAFKA_BOOTSTRAP_SERVERS=localhost:9092`; for databases, ensure the three schema names above exist and the configured account can access them.

## Eureka and Gateway

Eureka Server listens at `http://localhost:8761`. Service instances use the configured `EUREKA_SERVER_URL` and register under their application names. The Gateway resolves `lb://student-service`, `lb://course-service`, and `lb://marks-service` through Eureka. If a routed backend is unavailable, the Gateway returns a JSON `503 Service Unavailable` response.

## Kafka event flow

The shared event records are JSON-serialized using Spring Kafka's Jackson serializer. Events carry a unique `eventId` and `occurredAt` timestamp:

- `student-registered`: student ID, name, email, department
- `course-created`: course ID, name, and course code
- `student-enrolled`: enrollment ID, course ID, and student ID
- `marks-recorded`: mark ID, student/course IDs, subject, marks, and grade

Student Service publishes after persistence. Course Service consumes `student-registered` in consumer group `course-service`; it logs/handles valid events and retries processing twice after the first failure. Failed records are sent to `student-registered-dlt`. Topic creation configuration declares the four event topics and the DLT with one partition/replica for the local single-broker demonstration.

Producer send completion is asynchronous: a Kafka outage is logged and does not block unrelated CRUD completion. This sample does not implement a transactional outbox; deployments requiring guaranteed database/event atomicity should add an outbox and relay.

Inspect topics and consume events from the Kafka container:

```powershell
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic student-registered --from-beginning
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic student-registered-dlt --from-beginning
```

An example event:

```json
{
  "eventId": "c0c6a9c5-ec81-4a0d-9e83-8a38c1b56042",
  "studentId": 1,
  "name": "Asha Rao",
  "email": "asha.rao@example.test",
  "department": "Computer Science",
  "occurredAt": "2026-12-31T10:00:00Z"
}
```

## Service-to-service resilience

Course Service calls Student Service before enrollment. Marks Service verifies both Student and Course before creating marks. These lookups use Eureka-aware load balancing, Resilience4j retry, timeout settings from the HTTP client, and circuit breakers. A fallback returns an explicit service-unavailable error; a remote `404` remains a not-found condition and is not retried. See `resilience4j.*` and `DOWNSTREAM_RETRY_*` settings in service configuration. Circuit breaker state is local to each service instance.

## Postman

Import `postman/Student-Management-Microservices.postman_collection.json` and `postman/Student-Management-Local.postman_environment.json`. Select the Local environment and set `baseUrl` to `http://localhost:8080`. Create a student, then a course, use the returned IDs for enrollment and marks requests, and check the marks summary. Collection requests include student/course/marks CRUD, Gateway routes, health checks, and invalid-input examples.

## Automated tests

Run all module tests from this directory:

```powershell
.\mvnw.cmd clean test
```

The tests use JUnit 5, Mockito, MockMvc, H2, and Jackson; they do not require live Kafka, Eureka, or MySQL. These automated tests do not count as live infrastructure integration tests. Live Compose verification must be run separately and reported separately.

## Troubleshooting

- **Compose complains about missing variables:** create `.env` from `.env.example` and set non-empty local passwords.
- **MySQL port already in use:** retain default `MYSQL_HOST_PORT=3307` or choose another unused host port.
- **Apps cannot connect to MySQL:** confirm MySQL health with `docker compose ps`, allow the initialization script to finish, and inspect `docker compose logs mysql`.
- **Eureka UI has no service instances:** inspect application logs and verify `EUREKA_SERVER_URL`; apps must use `http://eureka-server:8761/eureka/` inside Compose and `http://localhost:8761/eureka/` when run on the host.
- **Kafka connection errors:** use `kafka:29092` between Compose containers and `localhost:9092` from host processes.
- **Course enrollment returns 503:** Student Service must be registered and responding before the request.
- **Marks request returns 404:** verify both referenced student and course IDs exist before recording marks.
- **Swagger is unavailable:** check that the corresponding service started and open its Swagger UI port directly.

## Learning outcomes and limitations

This project exercises REST microservices, JPA persistence, service discovery, API routing, validation, JSON Kafka events, consumer groups, retries/DLT, circuit breakers, API documentation, and isolated automated tests. It is an educational single-broker/single-replica local setup; it has no authentication, production secrets manager, high availability, outbox, distributed transactions, or cross-service referential constraints.
