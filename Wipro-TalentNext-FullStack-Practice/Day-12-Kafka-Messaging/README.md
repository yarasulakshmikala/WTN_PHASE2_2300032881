# Day 12: Apache Kafka - Event-Driven Microservices Messaging

Two independent Spring Boot services demonstrate asynchronous communication with Kafka. The order service validates and accepts orders, publishes JSON events to Kafka, and retains accepted orders in memory. The notification service consumes those events in its own consumer group and records simulated confirmations without calling the order service.

## Architecture

```mermaid
flowchart LR
    Client[REST client / Postman] -->|POST /api/orders| Order[Order Service :8081]
    Order -->|JSON OrderCreatedEvent| Topic[(order-created)]
    Topic -->|group: order-notification-group| Consumer[Notification Service :8082]
    Consumer --> Memory[(In-memory notifications)]
    Client -->|GET /api/notifications| Consumer
    Consumer -. retries exhausted .-> DLT[(order-created-dlt)]
```

## Technology stack

- Java 21
- Maven multi-module build
- Spring Boot 3.4.5 and Spring Kafka (version managed by Spring Boot)
- Apache Kafka 3.9.0 in single-node KRaft mode for local development
- Spring Web, Jakarta Bean Validation, Jackson JSON, Springdoc OpenAPI
- JUnit 5, Mockito, Spring Boot Test, Spring Kafka Test

## Folder structure

```text
Day-12-Kafka-Messaging/
|-- pom.xml
|-- docker-compose.yml
|-- README.md
|-- postman/
|   `-- Day-12-Kafka-Messaging.postman_collection.json
|-- order-service/
|   |-- pom.xml
|   `-- src/main, src/test
`-- notification-service/
    |-- pom.xml
    `-- src/main, src/test
```

## Kafka fundamentals

Kafka is a distributed append-only event log. Producers write records to named topics; consumers read them independently. A topic can have one or more partitions, and records with the same key are routed consistently to a partition. This practice setup uses one partition for each topic so it runs on a single local broker; increase partitions and replication for a multi-broker deployment.

### Producer and consumer

`order-service` is the producer. After input validation it creates an order and matching event, sends the JSON event with the order ID as the Kafka key, and waits up to ten seconds for the broker acknowledgement. The order is added to the service's in-memory store only after a successful publish. A broker error or timeout returns HTTP 503 rather than reporting false success.

`notification-service` listens to `order-created`. It uses `order-notification-group`, deserializes JSON into its local event DTO, validates the event, and simulates a confirmation by recording a notification and logging its order/customer/product details. It never makes an HTTP call to the order service. Processing is idempotent by order ID within the current process.

### Consumer groups and asynchronous communication

Consumers with the same group ID share a topic's partitions; with multiple partitions, Kafka can assign work among service instances in that group. A separate group gets its own offsets and can independently process the same event. The notification service's REST API is independent of order creation: after the order API returns, the notification becomes available when the consumer has processed the Kafka record.

### JSON event

The producer and consumer each define the same DTO fields:

```json
{
  "eventId": "e9c9978d-4c79-4419-a15e-2445575da570",
  "orderId": "42a83e08-04c3-4f4a-a55e-218b86a36ecf",
  "customerName": "Avery Johnson",
  "productName": "Wireless Headphones",
  "quantity": 2,
  "price": 79.95,
  "eventType": "ORDER_CREATED",
  "timestamp": "2026-12-31T04:30:00Z"
}
```

The producer uses Spring Kafka's JSON serializer. The consumer uses `ErrorHandlingDeserializer` delegating to Jackson's JSON deserializer, with a service-local default event type and trusted package.

## Run locally

Prerequisites: Java 21, Docker Desktop (or Docker Engine) with Compose, and internet access on the first Maven wrapper run to download Maven/dependencies if not cached.

1. Open a terminal in `Day-12-Kafka-Messaging`.
2. Start the Kafka broker:

   ```powershell
   docker compose up -d
   docker compose ps
   ```

   Wait until the `kafka` service reports healthy. The single KRaft broker is reachable by host-run applications at `localhost:9092`.

3. In a terminal, start the order service:

   ```powershell
   .\mvnw.cmd -pl order-service spring-boot:run
   ```

4. In a second terminal, start the notification service:

   ```powershell
   .\mvnw.cmd -pl notification-service spring-boot:run
   ```

   Each service declares `order-created` and `order-created-dlt`; Kafka's admin client creates them at startup. Both use `KAFKA_BOOTSTRAP_SERVERS` if you need to override the default `localhost:9092`.

5. Create an order with the Postman collection or:

   ```powershell
   Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/orders `
     -ContentType 'application/json' `
     -Body '{"customerName":"Avery Johnson","productName":"Wireless Headphones","quantity":2,"price":79.95}'
   ```

6. Poll `GET http://localhost:8082/api/notifications` until the notification appears. Kafka delivery and handling are asynchronous.

## Swagger UI

- Order service: <http://localhost:8081/swagger-ui.html>
- Notification service: <http://localhost:8082/swagger-ui.html>
- OpenAPI JSON: `/v3/api-docs` on each service

## REST APIs

| Service | Method | Endpoint | Purpose |
|---|---|---|---|
| Order | POST | `/api/orders` | Validate, publish, and create an order |
| Order | GET | `/api/orders` | List this process's accepted orders |
| Order | GET | `/api/orders/{orderId}` | Retrieve one order |
| Order | GET | `/api/orders/health` | Order service liveness |
| Notification | GET | `/api/notifications` | List consumed notifications |
| Notification | GET | `/api/notifications/{orderId}` | Retrieve a notification by order ID |
| Notification | GET | `/api/notifications/health` | Notification service liveness |

### Create order request

```json
{
  "customerName": "Avery Johnson",
  "productName": "Wireless Headphones",
  "quantity": 2,
  "price": 79.95
}
```

Successful response: HTTP `201 Created`, with generated `orderId`, `status: "CREATED"`, and `createdAt`. Invalid input returns HTTP 400 with a `validationErrors` map. If Kafka cannot acknowledge the event, the endpoint returns HTTP 503; no order is added to the in-memory store.

Example notification:

```json
{
  "notificationId": "generated-uuid",
  "orderId": "order-id-from-create-response",
  "customerName": "Avery Johnson",
  "productName": "Wireless Headphones",
  "quantity": 2,
  "price": 79.95,
  "message": "Order order-id-from-create-response confirmed for Avery Johnson",
  "receivedAt": "2026-12-31T04:30:00Z"
}
```

## Topics, partitions, retries, and dead letters

- `order-created`: event stream; one partition in local development.
- `order-created-dlt`: failed records after retries, with the original topic/partition/offset and exception metadata in Kafka headers.
- The notification listener retries processing twice after the initial attempt, waiting one second between attempts.
- JSON deserialization failures are wrapped by `ErrorHandlingDeserializer`, so they pass through the same retry/error-handler route instead of being silently dropped.
- The DLT recoverer uses a serializer that handles both JSON objects and original raw `byte[]` data, allowing malformed payloads to be preserved in the DLT.
- Consumer auto-commit is disabled and acknowledgement is per record; successful processing advances the group offset. A DLT is a holding area for investigation/replay, not an automatic retry queue.

For example, inspect topics and messages from inside the container:

```powershell
docker exec day12-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
docker exec day12-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic order-created --from-beginning
docker exec day12-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic order-created-dlt --from-beginning --property print.headers=true
```

## Postman and event-driven exercise

Import `postman/Day-12-Kafka-Messaging.postman_collection.json`. Run **Order Service → Create order** first; its test saves the returned ID. Then run **Notification Service → Retrieve notification by order ID**. If the consumer has not caught up yet, retry the GET. This demonstrates that the order API does not wait for notification-service processing.

## Tests

Run both modules:

```powershell
.\mvnw.cmd test
```

Run one service's tests:

```powershell
.\mvnw.cmd -pl order-service test
.\mvnw.cmd -pl notification-service test
```

Unit and MVC tests use mocks and do not require Docker or a live Kafka broker. DTO JSON round trips/read tests verify timestamp and decimal handling. These automated tests are not live Kafka integration tests.

## Troubleshooting

- **Broker connection refused:** Check `docker compose ps` and `docker compose logs kafka`; wait for health. Configure `KAFKA_BOOTSTRAP_SERVERS` if the broker is not on `localhost:9092`.
- **Order POST returns 503:** The order service could not receive a broker acknowledgement. Check Kafka and order-service logs, then retry after Kafka is healthy.
- **Notification not immediately available:** Consumer delivery is asynchronous. Check notification-service logs and poll the GET again.
- **Record appears in DLT:** Inspect DLT headers and payload; likely causes include invalid JSON or a repeatedly failing event. Fix the data/consumer issue before replay.
- **Port conflict:** Set `SERVER_PORT` for an application or change the host port mapping in `docker-compose.yml`.
- **Maven wrapper download fails:** Check network access/proxy configuration and rerun the wrapper command.
- **Reset local broker:** `docker compose down -v` removes the broker's local data volume. Use only when intentionally discarding test data.

## Learning outcomes

- Build producer/consumer services with Spring Kafka and JSON DTOs.
- Use Kafka topics, keys, consumer groups, and offsets.
- Design asynchronous event-driven service communication.
- Validate REST input and return clear error responses.
- Configure bounded retries, deserialization error handling, and a dead-letter topic.
- Test business behavior and JSON mapping without requiring a running broker.

## Limitations

Orders and notifications are stored in process memory and are lost on service restart. The local broker uses one node, one partition, and replication factor one; it is for learning only, not production availability or durability. The notification is simulated, not sent to an external email/SMS provider. Live Kafka integration is not claimed by the automated test suite.
