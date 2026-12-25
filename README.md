# EnergyDesk

## Project Overview

EnergyDesk is a Java backend for modeling capacity auctions in a gas transportation market. Operators manage network points and create auctions, shippers submit bids, and the system tracks auction and bid state through a REST API.

Network points represent ENTRY or EXIT locations. An auction has a bidding period, a separate capacity booking period, and a fixed amount of available capacity. The bidding period determines when bids may be submitted; auction allocation and physical gas flow are not implemented.

## Core Architecture

EnergyDesk is a modular monolith with a single Spring Boot application organized by business domain. Controllers delegate to transactional services, repositories provide JPA persistence, and domain modules share common exception and pagination utilities.

```mermaid
flowchart LR
    Client --> Controllers
    Controllers --> Services
    Services --> Repositories
    Repositories --> PostgreSQL
    Scheduler --> Services
```

## Key Features

- Operator and shipper management with paginated retrieval.
- Network point management for operator-owned ENTRY and EXIT points.
- Auction draft creation and publication as `DRAFT`, `SCHEDULED`, or `OPEN`.
- Scheduled transitions every five seconds from `SCHEDULED` to `OPEN`, then `OPEN` to `CLOSED`.
- Bid submission and updates only while the associated auction is `OPEN`.
- Bean Validation, JPA database constraints, centralized exception responses, and optimistic locking for concurrent bid updates.
- OpenAPI 3 documentation for the REST API.

The `AuctionStatus` enum also contains `ALLOCATED`, but no allocation workflow currently assigns it.

## Technology Stack

| Technology | Use |
| --- | --- |
| Java 21 | Application runtime and Docker images |
| Spring Boot 4.1.2 | REST application, scheduling, transactions, and configuration |
| Spring Data JPA / Hibernate | Persistence and database constraints |
| PostgreSQL | Runtime database |
| Maven Wrapper | Build and test execution |
| Springdoc OpenAPI 3.3.0 | Swagger UI and generated API documentation |
| JUnit Jupiter / Spring Test | Integration tests |
| Testcontainers | PostgreSQL-backed integration testing |

The project does not include Flyway; Hibernate uses `spring.jpa.hibernate.ddl-auto=update`.

## Getting Started

### Prerequisites

- Java 21
- Docker and Docker Compose
- Maven Wrapper or a local Maven installation

### Configure the environment

Create or update `server/.env` with PostgreSQL credentials:

```dotenv
DB_USERNAME=<database-user>
DB_PASSWORD=<database-password>
```

Docker Compose supplies `DB_URL` and PostgreSQL database settings to the application. The application also expects `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from the environment when run with Maven.

Do not commit real credentials.

### Start with Docker Compose

From `server/`:

```bash
docker compose up --build
```

Stop and remove the containers:

```bash
docker compose down
```

The Compose services expose the API on port `8080` and PostgreSQL 16 on the internal Compose network.

### Start with Maven

From `server/`:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/energydesk'
export DB_USERNAME='<database-user>'
export DB_PASSWORD='<database-password>'
./mvnw spring-boot:run
```

On Windows, set the same `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` variables before running `mvnw.cmd spring-boot:run`.

## API Documentation

When the application is running locally:

- Swagger UI: http://localhost:8080/api-docs-ui.html
- OpenAPI JSON: http://localhost:8080/v1/api-docs

The API uses versioned paths under `/api/v1/`:

- **Operators** - register and list operators.
- **Network Points** - create operator-owned points and list them globally or by operator.
- **Auctions** - create, publish, retrieve, and list auctions.
- **Bids** - submit, retrieve, update, and list bids.
- **Shippers** - register and list shippers.

## Testing

Run the test suite from `server/`:

```bash
./mvnw test
```

Tests use Spring integration-test infrastructure and Testcontainers; Docker must be available. The test configuration starts a PostgreSQL 15 Alpine container.

Important scenarios include auction creation and lifecycle transitions, bid validation and ownership checks, database persistence and constraints, and concurrent bid updates that verify JPA optimistic locking prevents lost updates.

## Current Scope and Limitations

- Auction allocation and allocation results are not implemented.
- Authentication and authorization are not implemented; bid updates currently receive `shipperId` as a request parameter.
- Physical gas nominations and flow processing are not implemented.
- There is no frontend application.
