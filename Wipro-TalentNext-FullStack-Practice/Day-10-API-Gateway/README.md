# Day 10 — Spring Cloud API Gateway

This project is the Day 10 gateway application only. It adds a reactive Spring Cloud Gateway as a single public entry point to the existing Day 09 Eureka, Department, and Employee applications. It does not duplicate or change the Day 09 services.

## Architecture and request flow

```text
Client
  -> API Gateway :8080
  -> Eureka service discovery + Spring Cloud LoadBalancer
  -> Department Service :8081 OR Employee Service :8082
  <- response through Gateway
  <- Client
```

The client uses a stable gateway URL instead of knowing service addresses. Explicit Gateway routes use `lb://department-service` and `lb://employee-service`. Eureka resolves these logical IDs to registered instances; LoadBalancer selects an instance. Gateway preserves the original `/api/...` path when forwarding.

## Technology and compatibility

- Java 21, Maven, Spring Boot 4.2.1
- Spring Cloud 2026.0.1
- Spring Cloud Gateway **Server WebFlux** (reactive Netty-based Gateway)
- Eureka Client, Spring Cloud LoadBalancer
- Spring Boot Actuator health endpoint
- JUnit 5, Spring Boot Test, Reactor WebFlux test utilities

Spring Cloud's [2026.0 release notes](https://github.com/spring-cloud/spring-cloud-release/wiki/Spring-Cloud-2026.0-Release-Notes) identify the release train as based on Spring Boot 4.2.0. The official [Gateway documentation](https://docs.spring.io/spring-cloud-gateway/reference/spring-cloud-gateway-server-webflux/starter.html) specifies the `spring-cloud-starter-gateway-server-webflux` starter and the reactive WebFlux/Netty runtime. The Gateway does not include Spring MVC or a servlet Gateway starter.

## Folder structure

```text
Day-10-API-Gateway/
|-- pom.xml
|-- mvnw, mvnw.cmd, .mvn/
|-- src/
|   |-- main/java/com/example/apigateway/
|   |   |-- ApiGatewayApplication.java
|   |   `-- filter/GatewayLoggingAndErrorFilter.java
|   `-- main/resources/application.yml
|-- postman/Day 10 API Gateway.postman_collection.json
`-- README.md
```

This folder contains a single standalone Gateway Maven application. Day 09 services are separate applications with their own databases, configuration, and ports.

## Gateway concepts

- **Single entry point:** clients address Gateway at `http://localhost:8080`.
- **Route predicate:** `Path` selects the route by the incoming API path.
- **Logical destination:** `lb://service-id` invokes Spring Cloud LoadBalancer and discovery rather than a fixed IP/port.
- **Eureka Client:** Gateway registers itself as `api-gateway` and fetches the service registry from Eureka.
- **Path preservation:** no `StripPrefix` or rewrite filter is configured, so `/api/departments/...` and `/api/employees/...` reach the services unchanged.
- **Health:** Actuator exposes `GET /actuator/health`.
- **Logging/errors:** a small global filter logs method/path and routing failures, then returns a JSON 503 if a downstream request fails before the response is committed.

## Route mapping

| Gateway request | Route ID | Eureka service ID | Forwarded request path |
|---|---|---|---|
| `/api/departments/**` | `department-service` | `department-service` | Same `/api/departments/**` path |
| `/api/employees/**` | `employee-service` | `employee-service` | Same `/api/employees/**` path |

These are the actual Day 09 controller mappings. Department Service supports `GET/POST /api/departments` and `GET/PUT/DELETE /api/departments/{id}`. Employee Service supports `GET/POST /api/employees`, `GET/PUT/DELETE /api/employees/{id}`, `GET /api/employees/department/{departmentId}`, and `GET /api/employees/{id}/details`.

All downstream operations can be accessed via the gateway by using the matching Gateway base URL and preserving the path. For example:

```text
Direct:  http://localhost:8081/api/departments
Gateway: http://localhost:8080/api/departments

Direct:  http://localhost:8082/api/employees/department/1
Gateway: http://localhost:8080/api/employees/department/1
```

The Gateway is transparent: it does not change request/response JSON or add a new API version prefix.

## Eureka and configuration

The Gateway application name is `api-gateway`; its default port is 8080. Eureka URL is configurable through `EUREKA_SERVER_URL` and defaults to `http://localhost:8761/eureka/`. `application.yml` sets both `register-with-eureka` and `fetch-registry` to true. It is an Eureka **client**, not an Eureka Server.

| Environment variable | Default | Purpose |
|---|---|---|
| `SERVER_PORT` | `8080` | Gateway HTTP port |
| `EUREKA_SERVER_URL` | `http://localhost:8761/eureka/` | Eureka registration and registry endpoint |

No database or credentials are required by Day 10 Gateway.

## Prerequisites and how to run

Install/use JDK 21. Create the Day 09 MySQL schemas and configure both service processes using their Day 09 README. Start applications in this order, each in a separate PowerShell terminal:

### 1. Day 09 Eureka Server

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\eureka-server
.\mvnw.cmd spring-boot:run
```

Dashboard: `http://localhost:8761`

### 2. Day 09 Department Service

Set `DB_URL=jdbc:mysql://localhost:3306/department_db`, `DB_USERNAME`, and `DB_PASSWORD` in this terminal, then:

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\department-service
.\mvnw.cmd spring-boot:run
```

Direct API: `http://localhost:8081`; Swagger UI: `http://localhost:8081/swagger-ui.html`.

### 3. Day 09 Employee Service

Set `DB_URL=jdbc:mysql://localhost:3306/employee_db`, `DB_USERNAME`, and `DB_PASSWORD` in this terminal, then:

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-09-Eureka-Service-Discovery\employee-service
.\mvnw.cmd spring-boot:run
```

Direct API: `http://localhost:8082`; Swagger UI: `http://localhost:8082/swagger-ui.html`.

### 4. Day 10 API Gateway

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-10-API-Gateway
.\mvnw.cmd spring-boot:run
```

Gateway API base URL: `http://localhost:8080`; health: `http://localhost:8080/actuator/health`.

Wait for both Day 09 services to appear on the Eureka dashboard before sending Gateway requests. Environment variables set in a PowerShell process apply only to that terminal/process; configure the database variables separately for each service.

## Swagger/OpenAPI

No Gateway Swagger aggregation UI is configured. The Gateway proxies the existing service APIs without owning their DTO contracts. Use Department Swagger at `http://localhost:8081/swagger-ui.html` and Employee Swagger at `http://localhost:8082/swagger-ui.html` to inspect the downstream operations. Those direct Swagger links also work when using the Day 09 services; API requests themselves can be made through `http://localhost:8080`.

## Postman

Import `postman/Day 10 API Gateway.postman_collection.json`. Its default `gatewayBaseUrl` is `http://localhost:8080`; collection variables `departmentId` and `employeeId` can be updated after creating records. Create a department before creating an employee that references it.

## Build and tests

```powershell
cd D:\Wipro-TalentNext-FullStack-Practice\Day-10-API-Gateway
.\mvnw.cmd clean package
```

The tests load Gateway context without requiring a live Eureka instance, inspect the configured route IDs and `lb://` destinations, verify route path predicates, check health and Eureka-client properties, and exercise the JSON 503 error filter. These checks do **not** prove live service registration or Gateway-to-Day-09 routing.

## Troubleshooting

- **Gateway returns 503:** confirm Eureka is running and both downstream applications have registered; check their Eureka URL and application names.
- **Gateway returns 404:** confirm the exact `/api/departments` or `/api/employees` path; the Gateway intentionally preserves these Day 09 paths.
- **Eureka dashboard has no services:** start the registry first, then wait for the services' initial registration.
- **Port conflict:** set `SERVER_PORT` in the relevant application terminal and update the URL accordingly.
- **Gateway fails to start:** this app uses reactive Gateway only; do not add `spring-boot-starter-webmvc` or the MVC Gateway starter.

## Learning notes and expected responses

The Gateway separates client addressing from service instance locations. Eureka maintains service IDs; Gateway route predicates select the downstream service; LoadBalancer uses the service ID to select a registered instance. The downstream response normally passes unchanged. If a routed downstream call errors before committing a response, the logging/error filter returns JSON with HTTP 503; health returns HTTP 200 with `{"status":"UP"}` when Gateway is healthy.

Live Eureka registration, dashboard availability, MySQL-backed startup, and requests through all four running applications must still be verified manually in the startup sequence above.
