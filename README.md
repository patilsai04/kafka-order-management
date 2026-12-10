# Kafka-Based Order Management System

An event-driven microservices application built using **Java 17, Spring Boot and Apache Kafka**, demonstrating asynchronous communication, distributed transaction coordination and reliable event publishing using the Saga choreography pattern.

## Overview

This project demonstrates how independent microservices coordinate an order-processing workflow through asynchronous event communication using Apache Kafka.

Instead of tightly coupling services through synchronous REST API communication, each microservice publishes and consumes events to coordinate business operations.

The application consists of three independent microservices:

1. **Order Service** – Creates and manages customer orders and publishes order events using the Transactional Outbox Pattern.
2. **Payment Service** – Processes payment requests and publishes payment success or failure events.
3. **Inventory Service** – Consumes payment events and updates inventory status according to the payment outcome.

Each microservice maintains its own business logic and database.

## Architecture

```text
                 Customer
                    |
                    v
              Order Service
                    |
                    v
              Order Database
                    |
              Outbox Table
                    |
             Outbox Scheduler
                    |
                    v
              Apache Kafka
                    |
              Order Created
                    |
                    v
              Payment Service
                    |
              Payment Database
                    |
           +--------+--------+
           |                 |
           v                 v
     Payment Success   Payment Failed
           |                 |
           +--------+--------+
                    |
                    v
              Apache Kafka
                    |
                    v
             Inventory Service
                    |
             Inventory Database
                    |
             Update Inventory
                  Status
```

*Architecture diagram is illustrative. The final event flow should reflect the actual Kafka topics and implemented consumer logic.*

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot | Microservice development |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| Apache Kafka | Event-driven communication |
| Spring Kafka | Kafka integration |
| Maven | Dependency management |
| Docker | Planned containerization |

## Microservices

### 1. Order Service

Responsible for creating and managing customer orders.

Responsibilities:
- Create and persist customer orders.
- Manage order status.
- Store outgoing events in the Outbox table.
- Publish pending events through a scheduled publisher.
- Communicate asynchronously using Kafka.

### 2. Payment Service

Responsible for processing payments associated with orders.

Responsibilities:
- Consume order-related events from Kafka.
- Process payment requests.
- Persist payment information.
- Publish Payment Success or Payment Failed events.
- Handle event-processing failures and duplicate event scenarios.

### 3. Inventory Service

Responsible for managing inventory status during the order-processing workflow.

Responsibilities:
- Consume payment result events.
- Update inventory status based on payment outcomes.
- Maintain inventory-related information in its own database.
- Handle duplicate event processing using idempotency mechanisms.

## Distributed Systems Concepts

### 1. Event-Driven Architecture

Services communicate through asynchronous Kafka events rather than directly depending on one another.

This reduces tight coupling between services and allows independent event processing.

### 2. Saga Choreography Pattern

The application uses the Saga choreography approach to coordinate business operations across independent microservices.

Each service performs its local transaction and publishes an event that triggers the next operation.

There is no central Saga orchestrator controlling the entire workflow.

### 3. Transactional Outbox Pattern

The Order Service uses the Transactional Outbox Pattern to solve the dual-write problem.

Instead of saving business data and publishing a Kafka event as two independent operations:

1. The order is saved in the database.
2. The corresponding event is saved in the Outbox table within the same database transaction.
3. A scheduled publisher checks for pending events.
4. Pending events are published to Kafka.
5. Successfully published events are marked as processed.

This helps ensure that events are not lost when Kafka is temporarily unavailable.

### 4. Idempotent Event Processing

Duplicate event delivery is possible in distributed systems, especially when consumers retry processing after failures.

The application uses database constraints or event tracking to prevent duplicate processing from producing unintended repeated business effects.

The objective is to ensure that processing the same event multiple times produces one intended business result.

## Project Structure

```text
kafka-order-management-system/
|
|-- order-service/
|   |-- src/
|   |-- pom.xml
|
|-- payment-service/
|   |-- src/
|   |-- pom.xml
|
|-- inventory-service/
|   |-- src/
|   |-- pom.xml
|
|-- README.md
|-- .gitignore
```

## Future Improvements

- Implement Dead Letter Topic (DLT) handling.
- Improve structured logging and event tracing.
- Containerize all three microservices using Docker.
- Configure Docker Compose for the complete application.
- Add integration testing for distributed workflows.
- Improve monitoring and observability.

## Learning Objectives

This project is developed as a practical learning project to understand:

- Microservices architecture.
- Asynchronous communication using Apache Kafka.
- Event producers and consumers.
- Saga choreography.
- Distributed transaction challenges.
- Transactional Outbox Pattern.
- Idempotent event processing.
- Failure handling in distributed systems.

## Project Status

**Under Development**

Currently implementing improved failure handling, logging and Docker-based deployment.

