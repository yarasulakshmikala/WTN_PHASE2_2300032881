# Day 11: Resilience4j - Circuit Breaker and Microservice Resilience

A Java 21 / Spring Boot 3.3.5 practice project that shows how a small order API can remain responsive when its product-service dependency fails or becomes slow. The three applications are independent Maven projects in this directory.

## 1. Objective

Build and exercise service discovery, RESTful product and order APIs, and Resilience4j Circuit Breaker, Retry, TimeLimiter, and honest degraded-service responses. An order is persisted only after its product lookup succeeds and the requested quantity is available.

## 2. Architecture

```mermaid
flowchart LR
    Client -->|REST :8082| Order[Order Service]
    Order -->|WebClient + Eureka lookup| Product[Product Service]
    Order -->|H2 ordersdb| OrderDB[(In-memory H2)]
    Product -->|H2 productsdb| ProductDB[(In-memory H2)]
    Eureka[Eureka Server :8761] -. registers .-> Order
    Eureka -. registers .-> Product
    Order -. discovers PRODUCT-SERVICE .-> Eureka
```

## 3. Technology stack

- Java 21, Maven, Spring Boot 3.3.5
- Spring Web MVC, Spring Data JPA, Jakarta Validation, H2
- Spring Cloud 2023.0.3 Netflix Eureka Client/Server and Spring Cloud LoadBalancer
- Spring WebClient for asynchronous downstream requests
- Resilience4j 2.2.0 Circuit Breaker, Retry and TimeLimiter
- Spring Boot Actuator, springdoc OpenAPI 2.6.0 / Swagger UI
- JUnit 5, Mockito, Spring Boot Test, MockMvc

## 4. Folder structure

```text
Day-11-Resilience4J/
|-- README.md
|-- postman/Resilience4j-Microservices.postman_collection.json
|-- eureka-server/
|   |-- pom.xml
|   `-- src/main, src/test
|-- product-service/
|   |-- pom.xml
|   `-- src/main, src/test
`-- order-service/
    |-- pom.xml
    `-- src/main, src/test
```

Each child directory is a separate runnable Maven application. There is intentionally no parent aggregator POM; build and run each service independently.

## 5. Application responsibilities

| App | Port | Responsibility |
|---|---:|---|
| `eureka-server` | 8761 | Standalone service registry and dashboard |
| `product-service` | 8081 | Product CRUD backed by in-memory H2 |
| `order-service` | 8082 | Order CRUD/read APIs, Eureka-aware WebClient product lookup, resilience protections and order H2 |

Both databases are in-memory and reset when their application stops. Product and order IDs are local to their respective services.

## 6. Resilience4j settings and behavior

The explicit registry configuration is in `order-service/src/main/java/com/wipro/talentnext/order/ResilienceConfiguration.java`:

| Protection | Configuration |
|---|---|
| Circuit Breaker | 50% failure rate; minimum 4 calls; count-based window of 8; 10-second OPEN wait; 2 HALF_OPEN trial calls |
| Retry | 3 total attempts; 250 ms wait; retries failures except downstream 4xx responses |
| TimeLimiter | 2-second timeout by default; cancels the future; configurable by `resilience.product.timeout` |

The protected operation is asynchronous: WebClient produces a `CompletableFuture`; TimeLimiter bounds its wait; Retry handles transient failures; Circuit Breaker observes the final protected result. A 404 is treated as a permanent product error (not retried or counted as a service outage).

## 7. Circuit Breaker states

```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: failure rate threshold reached after minimum calls
    OPEN --> HALF_OPEN: wait duration elapsed
    HALF_OPEN --> CLOSED: permitted trial calls succeed
    HALF_OPEN --> OPEN: a trial call fails
```

`GET /api/orders/resilience-status` reports state, failure rate, calls, and retry attempts. A manually opened breaker rejects the call quickly; the API responds `503` and does not create an order.

## 8. Retry

Transient network errors and timeouts are retried up to three total attempts with a 250 ms pause. Downstream 4xx responses (including product 404) are permanent and are not retried. Once retries are exhausted, the caller receives a structured `503` or `504`; no success-shaped fallback order is returned.

## 9. TimeLimiter

The WebClient request is converted to a `CompletableFuture`, which lets Resilience4j apply a 2-second TimeLimiter. The timeout is configurable using `resilience.product.timeout` (or `RESILIENCE_PRODUCT_TIMEOUT` if supplied as a Spring relaxed-binding environment variable). A timeout produces `504 Gateway Timeout`.

## 10. Fallback / degraded response

The service does not fabricate a product or persist an order when Product Service is unavailable. The exception handler returns an `ApiError` with timestamp, HTTP status, message and field errors (where applicable). Typical outcomes are `503 Service Unavailable` for unavailable/open-breaker and `504 Gateway Timeout` for a slow dependency. A product 404 is returned as `404`.

## 11. Start the applications

Prerequisites: JDK 21 and either Maven 3.6+ or the workspace Maven wrapper. In PowerShell, open three terminals at the repository root and run:

```powershell
.\Day-10-API-Gateway\mvnw.cmd -f .\Day-11-Resilience4J\eureka-server\pom.xml spring-boot:run
.\Day-10-API-Gateway\mvnw.cmd -f .\Day-11-Resilience4J\product-service\pom.xml spring-boot:run
.\Day-10-API-Gateway\mvnw.cmd -f .\Day-11-Resilience4J\order-service\pom.xml spring-boot:run
```

Start Eureka first, then Product Service, then Order Service. Alternatively, from each service folder use `mvn spring-boot:run` when Maven is installed. To use a non-default Eureka URL, set `EUREKA_URL` (include the `/eureka/` suffix).

## 12. Eureka dashboard

Open [http://localhost:8761](http://localhost:8761). After startup and registration, the registry should show `PRODUCT-SERVICE` and `ORDER-SERVICE`. Client registration can take several seconds.

## 13. Swagger URLs

- Product API: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
- Order API: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)
- OpenAPI JSON: `/v3/api-docs` on either service

## 14. REST endpoint table

| Service | Method | Path | Purpose |
|---|---|---|---|
| Product | POST | `/api/products` | Create product |
| Product | GET | `/api/products` | List products |
| Product | GET | `/api/products/{id}` | Product detail |
| Product | PUT | `/api/products/{id}` | Replace product fields |
| Product | DELETE | `/api/products/{id}` | Delete product |
| Order | POST | `/api/orders` | Place order after product lookup |
| Order | GET | `/api/orders` | List orders |
| Order | GET | `/api/orders/{id}` | Order detail |
| Order | GET | `/api/orders/product/{productId}` | Orders for a product |
| Order | GET | `/api/orders/resilience-status` | Circuit breaker and retry status |
| Order (optional) | GET | `/api/orders/demo/fallback` | Controlled local failure demonstration |

## 15. Sample requests

Create a product:

```json
{
  "name": "Keyboard",
  "description": "Mechanical keyboard",
  "price": 79.99,
  "stock": 10
}
```

Place an order (`POST http://localhost:8082/api/orders`):

```json
{
  "productId": 1,
  "quantity": 2
}
```

The total is computed from the product price and requested quantity.

## 16. Postman

Import `postman/Resilience4j-Microservices.postman_collection.json`. The collection defines base URL variables and requests for product CRUD, order create/list/read/search, status, validation, missing product, and optional controlled fallback. Create a product before running order-success requests. Postman is not required for automated tests.

## 17. Safely simulate downstream failure

The optional demo endpoint is disabled by default. To enable it locally, start Order Service with:

```powershell
$env:RESILIENCE_DEMO_ENABLED = "true"
.\Day-10-API-Gateway\mvnw.cmd -f .\Day-11-Resilience4J\order-service\pom.xml spring-boot:run
```

Then call `GET http://localhost:8082/api/orders/demo/fallback`. It creates a controlled local failed future inside Order Service: it does not call, change, or disrupt Product Service, and it never stores an order. It contributes failures to the local circuit breaker, making state transitions demonstrable. Disable the endpoint in shared/production environments.

For an actual downstream outage test, stop Product Service after both services register. Order requests will be retried and will receive a `503`/`504`; restart Product Service to recover.

## 18. Observe state transitions

Call `GET http://localhost:8082/api/orders/resilience-status` between failure requests. Four consecutive failed protected calls reach the configured minimum and may open the breaker; it waits 10 seconds before allowing two HALF_OPEN trials. A successful order request after Product Service is restored demonstrates recovery. The optional demo endpoint above can generate safe deterministic failures.

## 19. Expected responses

Successful order (`201 Created`):

```json
{
  "id": 1,
  "productId": 1,
  "productName": "Keyboard",
  "quantity": 2,
  "totalPrice": 159.98,
  "status": "PLACED"
}
```

Unavailable dependency (`503 Service Unavailable`), with no order created:

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Product service is unavailable; order was not placed",
  "fieldErrors": {}
}
```

Response timestamps vary. Product missing returns 404; invalid quantity returns 400; quantity greater than available stock returns 409; a timed-out dependency returns 504.

## 20. Troubleshooting

- **Port already in use:** stop the process on 8761, 8081 or 8082, or change that service's `server.port`.
- **No Eureka instances:** verify Eureka is running and `EUREKA_URL` points to the correct `/eureka/` endpoint; wait for registration.
- **Order service reports unavailable:** check Product Service health at `http://localhost:8081/actuator/health` (Actuator is enabled in the order service) and confirm `PRODUCT-SERVICE` appears in Eureka.
- **Product data disappeared:** each H2 database is in memory and resets on process shutdown.
- **Maven wrapper fails:** check network access for its Maven distribution/dependency downloads. The repository's Day 10 wrapper is used because this project does not duplicate wrapper files.
- **Demo route returns 404:** set `RESILIENCE_DEMO_ENABLED=true` when launching Order Service.

## 21. Learning outcomes

- Register and discover independent Spring Boot services through Eureka.
- Validate REST input and return consistent error bodies.
- Protect asynchronous service-to-service requests using Circuit Breaker, Retry and TimeLimiter.
- Distinguish permanent client errors from transient service failures.
- Keep order semantics honest by persisting only after all required checks succeed.
- Inspect resilience state and test degradation/recovery scenarios.

## Verification commands

Run each app's unit/integration tests independently from the repository root:

```powershell
.\Day-10-API-Gateway\mvnw.cmd -f .\Day-11-Resilience4J\eureka-server\pom.xml test
.\Day-10-API-Gateway\mvnw.cmd -f .\Day-11-Resilience4J\product-service\pom.xml test
.\Day-10-API-Gateway\mvnw.cmd -f .\Day-11-Resilience4J\order-service\pom.xml test
```
