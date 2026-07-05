# order-kafka-microservices

Asynchronous, event-driven order processing built with Spring Boot 4, Apache Kafka, and PostgreSQL.

## Services

| Service              | Port | Responsibility                                                                 |
|----------------------|------|----------------------------------------------------------------------------------|
| order-service        | 8081 | REST API, persists orders, publishes `order-events`, consumes `shipping-events` to complete orders |
| email-service        | 8082 | Consumes `order-events` (group `email-group`), logs email send                    |
| inventory-service    | 8083 | Consumes `order-events` (group `inventory-group`), logs stock reduction           |
| shipping-service     | 8084 | REST API, publishes `shipping-events` when a package is marked delivered          |
| notification-service | 8085 | Consumes `shipping-events` (group `notification-group`), logs delivery notifications |

## Infrastructure

```bash
docker-compose up -d
```

Starts Zookeeper (`2181`), Kafka (`9092`), and PostgreSQL (`5432`).

## Running the services

Each service is an independent Gradle project.

```bash
cd order-service && ./gradlew bootRun
cd email-service && ./gradlew bootRun
cd inventory-service && ./gradlew bootRun
cd shipping-service && ./gradlew bootRun
cd notification-service && ./gradlew bootRun
```

## End-to-end flow

1. Client sends `POST /api/orders` to `order-service` (port 8081).
2. `order-service` persists the order with status `PENDING`, publishes an `OrderCreatedEvent` to `order-events`, and immediately returns `201 Created`.
3. `email-service` consumes the event (`email-group`) and logs a confirmation email.
4. `inventory-service` consumes the event (`inventory-group`) and logs a stock reduction.
5. Once the shipper delivers the package, a call to `POST /api/shipping/{orderId}/deliver` on `shipping-service` (port 8084) publishes a `ShippingStatusEvent` with status `DELIVERED` to `shipping-events`.
6. `order-service` consumes `shipping-events` (group `order-group`); when the status is `DELIVERED`, it updates the order status to `COMPLETED` and saves it.
7. `notification-service` consumes `shipping-events` (group `notification-group`) and, on `DELIVERED`, logs a customer notification.

## Order status lifecycle

`PENDING` → `PROCESSING` → `COMPLETED` (or `FAILED`)

## Example requests

Create an order:

```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
        "customerName": "John Doe",
        "customerEmail": "john@gmail.com",
        "productName": "Laptop",
        "quantity": 1,
        "totalPrice": 1500
      }'
```

Mark an order as delivered:

```bash
curl -X POST http://localhost:8084/api/shipping/1/deliver
```
