# EnergyDesk

[![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)](https://www.oracle.com/java/technologies/downloads/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19-149ECA?logo=react&logoColor=white)](https://react.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)

EnergyDesk is a full-stack application for modeling capacity auctions in a gas transportation market. Its Spring Boot API manages operators, shippers, network points, auctions, and bids. Its React operational workspace provides a browser interface for registered operators and the remaining domain areas.

Network points represent ENTRY or EXIT locations owned by operators. Auctions define a bidding period, a capacity booking period, and available capacity. The bidding period determines when bids can be submitted.

## Why EnergyDesk

- Manage operators and shippers through validated REST APIs.
- Create and publish capacity auctions with draft, scheduled, open, and closed lifecycle states.
- Associate auctions with operator-owned ENTRY or EXIT network points.
- Submit and update bids while an auction is open.
- Protect concurrent bid updates with optimistic locking.
- Explore the API through Springdoc OpenAPI and Swagger UI.
- Use a React 19, TypeScript, and Tailwind CSS workspace with TanStack Query and React Hook Form.

## Architecture

EnergyDesk is a modular monolith:

- The Spring Boot application exposes versioned REST resources under `/api/v1`.
- Domain modules contain controllers, services, DTOs, entities, repositories, and validation.
- Spring Data JPA persists domain data in PostgreSQL.
- A scheduled task moves `SCHEDULED` auctions to `OPEN` and `OPEN` auctions to `CLOSED`.
- Vite serves the React client and proxies `/api` requests to the backend during development.

```mermaid
flowchart LR
    Browser["React client"] -->|"REST /api/v1"| API["Spring Boot REST API"]
    API --> Domains["Operators, shippers, network points, auctions, bids"]
    Domains --> JPA["Spring Data JPA"]
    JPA --> PostgreSQL[(PostgreSQL)]
    Scheduler["Lifecycle scheduler"] --> Domains
    API --> Swagger["OpenAPI / Swagger UI"]
```

## Technology

| Area | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1.2, Spring MVC, Spring Data JPA, Hibernate |
| Database | PostgreSQL 17 |
| API documentation | Springdoc OpenAPI 3.3.0, Swagger UI |
| Frontend | React 19, TypeScript 6, Vite 8, Tailwind CSS 4 |
| Frontend state/forms | TanStack Query, React Hook Form, Zod |
| Build and tests | Maven Wrapper, JUnit, Spring Test, Testcontainers, Vitest, Testing Library |
| Development | Docker Compose, Lefthook |

## Getting Started

### Prerequisites

- Java 21
- Docker and Docker Compose
- Node.js 22.13 or newer in the Node 22 release line, or Node.js 24+
- npm

The backend can be run with Maven even if Docker is not used, provided PostgreSQL is available. Docker is required by the Testcontainers-backed integration tests.

### Start the full stack with Docker Compose

Create `server/.env`:

```dotenv
DB_USERNAME=energydesk
DB_PASSWORD=replace-with-a-local-password
```

Start PostgreSQL, the Spring Boot API, and the React client:

```bash
cd server
docker compose up --build
```

The services are available at:

- React client: http://localhost:5173
- REST API: http://localhost:8080
- Swagger UI: http://localhost:8080/api-docs-ui.html
- OpenAPI JSON: http://localhost:8080/v1/api-docs

Stop the stack with `docker compose down`. Add `-v` if you also want to remove the PostgreSQL volume.

### Run the backend with Maven

```bash
cd server
export DB_URL='jdbc:postgresql://localhost:5432/energydesk'
export DB_USERNAME='<database-user>'
export DB_PASSWORD='<database-password>'
./mvnw spring-boot:run
```

On Windows PowerShell, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` before running `mvnw.cmd spring-boot:run`.

`server/application.properties` enables Hibernate schema updates with `spring.jpa.hibernate.ddl-auto=update`.

### Run the frontend

```bash
cd client
npm ci
cp .env.example .env
npm run dev
```

Open http://localhost:5173.

During local Vite development, API calls use the relative `/api` path and are proxied to `http://localhost:8080`. Set `VITE_API_BASE_URL` to a different API origin when needed:

```dotenv
VITE_API_BASE_URL=http://localhost:8080
```

## API Overview

All resources use `/api/v1/` paths:

| Resource | Operations |
| --- | --- |
| `/operators` | Register operators; list operators with pagination |
| `/shippers` | Register shippers; list shippers with pagination |
| `/network-points` | Create points for an operator; list points globally or by operator |
| `/auctions` | Create drafts, publish auctions, retrieve details, and list or filter auctions |
| `/bids` | Submit, retrieve, update, and list bids |

Example operator request:

```bash
curl --request POST http://localhost:8080/api/v1/operators \
  --header 'Content-Type: application/json' \
  --data '{
    "companyName": "Example Energy",
    "address": "15 Example Street, London, United Kingdom",
    "email": "alex@example.com",
    "phone": "+442000000000"
  }'
```

The complete request and response schemas are available in Swagger UI.

## Testing

Backend tests:

```bash
cd server
./mvnw test
```

Frontend checks and tests:

```bash
cd client
npm run check:quick
npm test
npm run build
```

`check:quick` runs Prettier validation, ESLint, and TypeScript checking.

## Current Scope

- The React client currently implements the operational shell and operator registration/listing workflow.
- Auction, bid, shipper, and network-point pages are placeholders.
- Authentication and authorization are not implemented.
- Auction allocation, physical gas nominations, and gas-flow processing are not implemented.
- Bid update requests currently identify the shipper through the API request rather than an authenticated user.

## Help and Support

- [Open an issue](https://github.com/malempatiu/EnergyDesk/issues) for bugs, feature requests, or setup problems.
- Use Swagger UI for API endpoint details while the backend is running.
- Review the source in `server/src` and `client/src` for implementation-specific behavior.

## Contributing

Contributions are welcome. Before submitting changes:

1. Create an issue or discuss the intended change.
2. Add focused backend or frontend tests for behavior that is changing.
3. Run the relevant test and formatting checks.
4. Keep API changes aligned with the existing versioned `/api/v1` conventions.

You can start frontend work from `client/AGENTS.md`, which contains repository-specific UI guidance.

EnergyDesk is maintained by [Ugesh Malempati](https://github.com/malempatiu).
