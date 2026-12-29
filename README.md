# EnergyDesk

## Project Overview

EnergyDesk is a full-stack application for modeling capacity auctions in a gas transportation market. The Spring Boot API manages operators, shippers, network points, auctions, and bids. The React client provides an operational workspace for these domains.

Network points represent ENTRY or EXIT locations. An auction has a bidding period, a separate capacity booking period, and a fixed amount of available capacity. The bidding period determines when bids may be submitted. Auction allocation and physical gas flow are not implemented.

## Domain modelling and High level Architecture

<img width="1652" height="1088" alt="EnergyDesk" src="https://github.com/user-attachments/assets/68aa8b63-daf2-4667-a423-3e15d0dfc6ea" />


EnergyDesk is a modular monolith with a single Spring Boot application organized by business domain. Controllers delegate to transactional services, repositories provide JPA persistence, and domain modules share common exception and pagination utilities.

```mermaid
flowchart LR
    subgraph People["API clients"]
        Operator["Operators"]
        Shipper["Shippers"]
        Browser["Browser"]
    end

    subgraph Client["React client · Vite"]
        UI["Operational workspace UI"]
    end

    subgraph App["EnergyDesk · Spring Boot"]
        direction LR
        API["REST API<br/>Spring MVC controllers"]
        Docs["OpenAPI / Swagger UI"]

        subgraph Domains["Business modules"]
            direction TB
            Auction["Auction"]
            Bid["Bid"]
            NetworkPoint["Network point"]
            Parties["Operator · Shipper"]
        end

        Shared["Shared concerns<br/>validation · errors · pagination"]
        Repositories["Spring Data JPA repositories"]
        Scheduler["Auction lifecycle scheduler"]
    end

    Database[("PostgreSQL")]

    Operator --> API
    Shipper --> API
    Browser --> UI
    UI -->|"REST /api/v1"| API
    API --> Auction
    API --> Bid
    API --> NetworkPoint
    API --> Parties
    Auction --> Repositories
    Bid --> Repositories
    NetworkPoint --> Repositories
    Parties --> Repositories
    Repositories --> Database
    Scheduler -->|"scheduled status transitions"| Auction
    Docs -. "documents" .-> API
    Shared -. "supports" .-> API
    Shared -. "supports" .-> Domains

    classDef client fill:#f2f5f7,stroke:#8796a2,color:#263640,stroke-width:1px
    classDef api fill:#e7eef4,stroke:#58758a,color:#243b4a,stroke-width:1px
    classDef domain fill:#e8f0e9,stroke:#6b836f,color:#2c4030,stroke-width:1px
    classDef shared fill:#f5f0e5,stroke:#a18a58,color:#493d26,stroke-width:1px
    classDef persistence fill:#eeedf5,stroke:#797698,color:#36354b,stroke-width:1px
    class Operator,Shipper client
    class API,Docs api
    class Auction,Bid,NetworkPoint,Parties domain
    class Shared,Scheduler shared
    class Repositories,Database persistence
```

## Key Features

- Operator and shipper management with paginated retrieval.
- Network point management for operator-owned ENTRY and EXIT points.
- Auction draft creation and publication as `DRAFT`, `SCHEDULED`, or `OPEN`.
- Scheduled transitions every five seconds from `SCHEDULED` to `OPEN`, then `OPEN` to `CLOSED`.
- Bid submission and updates only while the associated auction is `OPEN`.
- Bean Validation, JPA database constraints, centralized exception responses, and optimistic locking for concurrent bid updates.
- OpenAPI 3 documentation for the REST API.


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
| React 19 / TypeScript 6 | Browser application |
| Vite 8 | Frontend development and production builds |
| TanStack Query / React Hook Form / Zod | API state, forms, and validation |
| Tailwind CSS 4 | Client styling |
| Vitest / Testing Library / MSW | Frontend unit and integration tests |

Hibernate uses `spring.jpa.hibernate.ddl-auto=update`.

## Getting Started

### Prerequisites

- Java 21
- Docker and Docker Compose
- Maven Wrapper or a local Maven installation
- Node.js 22.13+ or 24+ and npm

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

The Compose services expose the API on port `8080` and PostgreSQL 15 on the internal Compose network.

### Start with Maven

From `server/`:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/energydesk'
export DB_USERNAME='<database-user>'
export DB_PASSWORD='<database-password>'
./mvnw spring-boot:run
```

On Windows, set the same `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` variables before running `mvnw.cmd spring-boot:run`.

### Start the frontend

In a second terminal, from `client/`:

```bash
npm install
cp .env.example .env
npm run dev
```

Open http://localhost:5173. The Vite development server proxies `/api` requests to the backend at `http://localhost:8080`.

To build or preview the production client:

```bash
npm run build
npm run preview
```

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

Run the backend test suite from `server/`:

```bash
./mvnw test
```

Tests use Spring integration-test infrastructure and Testcontainers (Docker must be available). The test configuration starts a PostgreSQL 15 Alpine container.

Important scenarios include auction creation and lifecycle transitions, bid validation and ownership checks, database persistence and constraints, and concurrent bid updates that verify JPA optimistic locking prevents lost updates.

Run frontend checks and tests from `client/`:

```bash
npm run check:quick
npm test
npm run build
```

`check:quick` runs Prettier validation, ESLint, and TypeScript checking.

## Current Scope and Limitations

- Auction allocation and allocation results are not implemented.
- Authentication and authorization are not implemented (bid updates currently receive `shipperId` as a request parameter).
- Physical gas nominations and flow processing are not implemented.
- The React client currently implements the operator registration and listing workflow; auction, bid, shipper, and network-point pages are placeholders.
