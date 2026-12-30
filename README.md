# Webhook & Notification Engine

The Kotlin/Spring Boot webhook engine for registering endpoints, publishing events, and reliably delivering signed JSON notifications.

## Key features

- Transactional outbox: events and delivery tasks are persisted atomically
- HMAC-SHA256 signatures with `sha256=` hex output
- HTTP webhook delivery through Spring `RestClient`
- Exponential backoff retry: 10s, 30s, 2m, 10m, then 30m
- Dead-letter state after the configured maximum attempts
- Monitoring and manual retry APIs
- PostgreSQL persistence with Flyway migrations
- Swagger UI / OpenAPI documentation
- Validation and clean JSON error responses

## Tech stack

- Kotlin 2.4
- Java 21
- Spring Boot 4.2.1
- Spring Data JPA / Hibernate
- PostgreSQL 16
- Flyway
- Validation
- Springdoc OpenAPI 3
- Gradle Kotlin DSL
- JUnit 5 / Mockito

## Architecture flow

1. `POST /api/events` validates an event type and arbitrary JSON payload.
2. `EventService` normalizes the event type, serializes the payload, and saves the `WebhookEvent`.
3. Active endpoints are loaded and filtered by their comma-separated subscribed event types.
4. A `WebhookDelivery` in `PENDING` status is created for every matching endpoint.
5. The event and delivery rows are committed in one transaction, forming the transactional outbox.
6. The scheduled worker polls due `PENDING`/`FAILED` deliveries.
7. `DeliveryService` signs the exact JSON payload with the endpoint secret and POSTs it with webhook headers.
8. 2xx responses mark the delivery `DELIVERED`; failures use backoff retry or become `DEAD_LETTER`.
9. Operators can inspect deliveries and manually reset a failed/dead-letter delivery to `PENDING`.

## Quick start

Requirements: Java 21, Docker, and Gradle wrapper.

```powershell
docker compose up -d
.\gradlew.bat bootRun
```

PostgreSQL is exposed on `localhost:5436`, database `webhook_hub`, user/password `postgres`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/endpoints` | Register endpoint |
| GET | `/api/endpoints` | List endpoints |
| GET | `/api/endpoints/{id}` | Get endpoint |
| PATCH | `/api/endpoints/{id}/status` | Enable/disable endpoint |
| POST | `/api/events` | Publish event/outbox task |
| GET | `/api/events` | List events |
| GET | `/api/events/{id}` | Get event |
| GET | `/api/deliveries?status=PENDING` | List/filter deliveries |
| GET | `/api/deliveries/{id}` | Get delivery |
| POST | `/api/deliveries/{id}/retry` | Reset delivery for manual retry |

## curl examples

Register an endpoint:

```powershell
curl.exe -X POST http://localhost:8080/api/endpoints -H "Content-Type: application/json" -d "{\"url\":\"https://example.com/webhook\",\"description\":\"Order notifications\",\"eventTypes\":[\"order.confirmed\",\"stock.low\"]}"
```

Publish an event:

```powershell
curl.exe -X POST http://localhost:8080/api/events -H "Content-Type: application/json" -d "{\"eventType\":\"order.confirmed\",\"payload\":{\"orderId\":42,\"total\":99.95}}"
```

List failed deliveries:

```powershell
curl.exe "http://localhost:8080/api/deliveries?status=FAILED"
```

Manually retry delivery 1:

```powershell
curl.exe -X POST http://localhost:8080/api/deliveries/1/retry
```

## Tests

```powershell
.\gradlew.bat test
```
