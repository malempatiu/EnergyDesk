# EnergyDesk

## Project Overview

EnergyDesk is a backend platform for modeling gas transportation capacity auctions. It is designed around the operations of a Transmission System Operator (TSO) and the market participants that request capacity.

An operator publishes capacity at a network entry or exit point for a defined booking period. Shippers submit bids during an auction's bidding window. Closing an auction ends the bidding period; allocation, settlement, and actual gas-flow operations are separate concepts and are not implemented in this repository.

**Users modeled by the application**

- **Operators / TSOs** register company information, own network points, and create capacity auctions.
- **Shippers** register company information and submit or update bids for open auctions.

**Booking vs. physical flow:** a successful capacity booking grants a right to use network capacity during `capacityStartTime` to `capacityEndTime`. It does not represent or execute physical gas nominations or gas flow.

## Key Features

### Implemented

- **Operator management** - register operators and retrieve them with server-side pagination.
- **Shipper management** - register shippers with unique email addresses and retrieve them with pagination.
- **Network point management** - create ENTRY or EXIT network points owned by an operator and list points globally or for one operator.
- **Auction draft management** - create drafts for an existing network point, validate bidding and capacity periods, and reject overlapping booking periods.
- **Auction publication and lifecycle** - publish drafts as `SCHEDULED` or `OPEN`, list/filter auctions by status, and retrieve auction details.
- **Automatic auction status transitions** - move scheduled auctions to `OPEN` and open auctions to `CLOSED` every five seconds.
- **Bid submission** - submit one bid per shipper per open auction and validate it against auction limits.
- **Bid updates** - replace the requested capacity and price on an existing bid while the auction remains open.
- **Bid retrieval** - retrieve one bid or a paginated list of bids.
- **Validation** - use Bean Validation constraints and a class-level auction-period validator for request data.
- **Centralized exception handling** - return consistent JSON error responses for validation, missing resources, conflicts, integrity violations, bad requests, and optimistic locking failures.
- **Optimistic locking** - use a JPA `@Version` field on bids to prevent concurrent updates from silently overwriting one another.
- **OpenAPI documentation** - expose Swagger UI and a generated OpenAPI document with operation and schema descriptions.

No frontend application is included.

## Auction Lifecycle

The implementation defines these statuses:

| Status | Meaning |
| --- | --- |
| `DRAFT` | Created but not published. |
| `SCHEDULED` | Published; opening time is in the future. |
| `OPEN` | Bids may be created or updated. |
| `CLOSED` | The closing time has arrived and bid modifications are rejected. |
| `ALLOCATED` | Defined in the status enum, but no allocation operation or transition currently sets this status. |

The auction lifecycle currently implemented is:

- Publishing a draft with an opening time in the future sets `SCHEDULED`; publishing with an opening time already reached sets `OPEN`.
- The scheduler executes `AuctionStatusScheduler.updateAuctionStatuses()` every **5,000 ms (5 seconds)**.
- Scheduled auctions whose `openingTime <= now` become `OPEN`.
- Open auctions whose `closingTime <= now` become `CLOSED`.

There are three distinct periods:

1. **Bidding period:** `openingTime` to `closingTime`.
2. **Allocation:** the process that would decide which bids receive capacity after closing. It is not implemented.
3. **Capacity booking period:** `capacityStartTime` to `capacityEndTime`, beginning after the bidding window closes. Allocated capacity would be usable during this period, but allocation results do not exist yet.

## Bid Rules

- A shipper may submit **only one bid per auction**. This is enforced by an application lookup and a database unique constraint on `(auction_id, shipper_id)`.
- The same shipper may bid on different auctions.
- A bid can be updated only while its auction is `OPEN`.
- Updates require the supplied `shipperId` to match the bid owner. This identifier is currently passed as a request parameter; authentication does not derive it.
- Requested capacity must be greater than zero.
- Requested capacity must not exceed the auction's `availableCapacity`.
- There is no restriction preventing the sum of requested capacity across all bids from exceeding auction capacity.
- The bid price must be greater than zero and at least the auction's `minimumBidPrice`.
- A bid may have up to 12 integer digits and 3 decimal places for requested capacity.
- A bid price may have up to 12 integer digits and 4 decimal places.
- The submitted timestamp does not change during an update; the update timestamp is refreshed.
- The bid entity uses JPA optimistic locking through `@Version`. Concurrent updates can produce `ObjectOptimisticLockingFailureException`, which is returned as HTTP 409.

**Allocation is not implemented.** Closing an auction does not rank bids, reserve capacity, calculate allocation results, or create booking/settlement records.

## Technology Stack

| Technology | Confirmed use |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.1.2 |
| Spring Web MVC | REST controllers and API version path segments |
| Spring Data JPA / Hibernate | Repositories, entities, transactions, and optimistic locking |
| PostgreSQL | Runtime database |
| Maven | Build and test runner; Maven Wrapper is included |
| Flyway | **Not included**: no Flyway dependency or migration files are present |
| Springdoc OpenAPI | `springdoc-openapi-starter-webmvc-ui` 3.3.0 |
| Bean Validation / Hibernate Validator | Request validation |
| Lombok | Entity, DTO-adjacent, and service boilerplate |
| JUnit Jupiter | Test framework |
| Spring Boot test starters | Integration and MVC testing |
| Testcontainers | PostgreSQL 15 Alpine integration-test database |
| JavaFaker | Test data generation |

## Architecture

The application is a **modular monolith**: one Spring Boot executable, organized by business domain into `auction`, `bid`, `operator`, `shipper`, and `networkpoint` packages, with shared exception and pagination utilities.

Each domain generally separates:

- **Controller** - maps versioned REST requests and exposes OpenAPI metadata.
- **Service interface/implementation** - owns business rules and transaction boundaries.
- **Repository** - Spring Data JPA queries and persistence operations.
- **Entity** - JPA persistence model.
- **DTO** - validation-bearing request records and response models.

Service mutations use `@Transactional`; read operations use `@Transactional(readOnly = true)` where declared. The database model is maintained by Hibernate with `spring.jpa.hibernate.ddl-auto=update`. This repository contains no Flyway migrations, migration runner dependency, or separate schema setup scripts.

```mermaid
flowchart LR
    Client["API client / Swagger UI"]

    subgraph SpringBoot["EnergyDesk Spring Boot application"]
        Controllers["Controllers\nOperators, Shippers, Network Points,\nAuctions, Bids"]
        Validation["Bean Validation\nAuction period validator"]
        Services["Domain Services\nRules and transactions"]
        Repositories["Spring Data JPA Repositories"]
        Scheduler["Auction status scheduler\nfixed rate: 5 seconds"]
        Exceptions["Global exception handler"]

        Controllers --> Validation
        Controllers --> Services
        Services --> Repositories
        Scheduler --> Services
        Services --> Exceptions
    end

    Database[("PostgreSQL")]

    Client --> Controllers
    Repositories --> Database
```

## Database Model

The JPA entities create or update these tables: `operators`, `network_points`, `auctions`, `bids`, and `shippers`. Hibernate uses the configured `ddl-auto=update` setting rather than Flyway migrations.

```mermaid
erDiagram
    OPERATORS {
        uuid id PK
        varchar company_name
        varchar email UK
        varchar address
        varchar phone
        timestamp created_at
    }

    NETWORK_POINTS {
        uuid id PK
        varchar name
        varchar country
        varchar flow_unit
        varchar type_of_gas
        varchar point_type
        uuid operator_id FK
        timestamp created_at
    }

    AUCTIONS {
        uuid id PK
        varchar title
        numeric available_capacity
        numeric minimum_bid_price
        timestamp opening_time
        timestamp closing_time
        timestamp capacity_start_time
        timestamp capacity_end_time
        varchar auction_status
        uuid network_point_id FK
        timestamp created_at
    }

    SHIPPERS {
        uuid id PK
        varchar company_name
        varchar email UK
        varchar address
        varchar phone
        timestamp created_at
    }

    BIDS {
        uuid id PK
        uuid auction_id FK
        uuid shipper_id FK
        numeric required_capacity
        numeric bid_price
        timestamp submitted_at
        timestamp updated_at
        bigint version
    }

    OPERATORS ||--o{ NETWORK_POINTS : owns
    NETWORK_POINTS ||--o{ AUCTIONS : has
    AUCTIONS ||--o{ BIDS : receives
    SHIPPERS ||--o{ BIDS : submits
```

The bid table has a unique constraint on `(auction_id, shipper_id)`. 

## API Documentation

When the application is running locally on port `8080`:

- **Swagger UI:** http://localhost:8080/api-docs-ui.html
- **OpenAPI JSON:** http://localhost:8080/v1/api-docs

The API uses versioned paths beginning with `/api/v1/...`.

| Resource group | Purpose |
| --- | --- |
| Operators | Register and retrieve operators. |
| Network Points | Create points for operators and list global or operator-owned points. |
| Auctions | Create drafts, publish, retrieve, list, filter, and schedule lifecycle transitions. |
| Bids | Create, retrieve, update, and list bids. |
| Shippers | Register and retrieve shippers. |

Swagger UI is generated from controller mappings and OpenAPI annotations in the source code.

## Getting Started

### Prerequisites

- Java 21
- Maven-compatible environment, or use the included Maven Wrapper
- PostgreSQL
- Docker, if running the Testcontainers-backed test suite

### Clone and enter the repository

```bash
git clone <repository-url>
cd EnergyDesk/server
```

The Spring Boot module is under `server/`.

### Set up PostgreSQL

Create a PostgreSQL database and a database user for the application. The application does not create a PostgreSQL server or database; supply connection details through environment variables.

Example local shell variables only (replace placeholders):

```bash
export DB_URL='jdbc:postgresql://localhost:5432/<database-name>'
export DB_USER_NAME='<database-user>'
export DB_PASSWORD='<database-password>'
```

Do not use real credentials in source control or documentation.

The JPA setting `spring.jpa.hibernate.ddl-auto=update` creates or updates tables for entities at startup. No Flyway migration command is required or available because Flyway is not configured.

### Start the application

```bash
cd server
./mvnw spring-boot:run
```

On Windows:

```powershell
cd server
.\mvnw.cmd spring-boot:run
```

The application listens on Spring Boot's default port, `8080`, unless overridden externally.

## Configuration

The application currently uses `server/src/main/resources/application.properties`.

| Property or variable | Current use |
| --- | --- |
| `spring.application.name` | Set to `server`. |
| `DB_URL` | PostgreSQL JDBC URL used by `spring.datasource.url`. |
| `DB_USER_NAME` | PostgreSQL username used by `spring.datasource.username`. |
| `DB_PASSWORD` | PostgreSQL password used by `spring.datasource.password`. |
| `spring.jpa.hibernate.ddl-auto` | Set to `update`. |
| `spring.jpa.show-sql` | Set to `true`. |
| `spring.jpa.properties.hibernate.format_sql` | Set to `true`. |
| `spring.mvc.apiversion.use.path-segment` | Set to `1` for path-segment API version handling. |
| `springdoc.api-docs.path` | Set to `/v1/api-docs`. |
| `springdoc.swagger-ui.path` | Set to `/api-docs-ui.html`. |
| `springdoc.writer-with-default-pretty-printer` | Enables pretty-printed OpenAPI JSON. |
| `springdoc.swagger-ui.try-it-out-enabled` | Enables Swagger UI request execution. |
| `springdoc.swagger-ui.disable-swagger-default-url` | Uses the configured project OpenAPI URL. |

The scheduler interval is fixed in `AuctionStatusScheduler` at `5000` milliseconds. It is not configurable through an application property.

## Testing

Run the complete test suite from the module directory:

```bash
cd server
./mvnw test
```

Tests use Spring Boot integration-test infrastructure and Testcontainers. The test configuration starts PostgreSQL `postgres:15-alpine`, so Docker must be available for test execution.

Confirmed coverage includes:

- Operator and shipper creation, validation, duplicate email handling, and repository persistence.
- Network-point validation and global/operator-owned pagination.
- Auction creation, period validation, overlap detection, pagination, status filtering, and publication.
- Auction transitions from `SCHEDULED` to `OPEN` to `CLOSED`.
- Bid creation for open auctions and rejection for draft, scheduled, closed, allocated, missing, or duplicate cases.
- Minimum price, zero/negative values, decimal precision, and available-capacity validation.
- Bid updates, ownership checks, update timestamps, and prevention of duplicate bid creation.
- Bid pagination and detail retrieval.
- Concurrent bid updates and optimistic-lock conflict behavior.

## Current Limitations and Future Improvements

These capabilities are not implemented in the current codebase:

- **Auction allocation engine** - there is no ranking or capacity-allocation algorithm.
- **Allocation results and settlement** - no winner records, allocated capacity, invoices, or settlement workflow exist.
- **Authentication and authorization** - shipper identity is supplied by `shipperId` in a request parameter, and no security framework is configured.
- **Physical nominations and gas flow** - network points and capacity periods are modeled, but nominations and real/operational flow are absent.
- **Frontend application** - the repository provides a REST backend only.
- **Explicit schema migrations** - Flyway is absent; database schema changes depend on Hibernate `ddl-auto=update`.
- **Production infrastructure** - no deployment manifests, containers, CI/CD configuration, or production hardening are included.

The `ALLOCATED` enum value is reserved in the model but no implemented workflow assigns it.

## Project Status

EnergyDesk is a working educational REST backend covering operator, shipper, network-point, auction, and bid data models with lifecycle scheduling and bid validation. It is suitable for learning and local demonstration, not yet as a production energy-market platform: allocation, authentication, physical-gas operations, migration tooling, frontend support, and production infrastructure are not implemented.
