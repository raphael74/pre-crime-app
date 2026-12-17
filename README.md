# Pre-Crime Application

This application is a reference implementation of **Domain-Driven Design (DDD)** and **Onion Architecture** using a
modern Kotlin/Spring Boot backend and an Angular frontend. It is themed around a futuristic "Pre-Crime" department.

## Purpose

The project demonstrates:

- **Onion Architecture**: Strict separation between `domain`, `application`, and `infrastructure` layers.
- **DDD Patterns**: Implementation of Aggregates, Entities, Value Objects, Domain Events, and Repositories using
  the project's own stereotype annotations in `org.example.precrime.stereotype` (module `pre-crime-stereotype`).
- **Event-Driven Communication**: Using **Kafka** for asynchronous communication between aggregates.
- **Transactional Outbox Pattern**: Ensuring reliable event delivery without distributed transactions.
- **OpenAPI-First**: API-first development with generated DTOs and Controller interfaces for both Backend and Frontend.

## Concept

The application is loosely based on the movie **"Minority Report"**. It models a futuristic "Pre-Crime" department
where:

- **Vision (Precog Division)**: Foresees future crimes and publishes visions.
- **Pre-Arrest (Law Enforcement)**: Responds to these visions by initiating a "pre-arrest" process, which must
  subsequently be confirmed (arrested) or cancelled.
- **Statistic (Feedback Loop)**: Successful arrests are reported back to update global prevention statistics.
- **Pre-emptive Apology**: Automatically issues apologies and "compensation" statements (with dystopian recovery fees)
  to the family of the pre-arrested individual.
- **Perpetrator**: Management of individuals identified as potential future criminals.
- **Audit**: Centralized auditing of all domain events.

## Domain Model

The following diagram illustrates the core aggregates and their relationships via ID references:

```mermaid
classDiagram
    direction LR
    class Vision {
        VisionId id
        AggregateVersion version
        PerpetratorId perpetratorId
        CrimeType crimeType
        OffsetDateTime foreseenAt
    }
    class PreArrest {
        PreArrestId id
        AggregateVersion version
        VisionId visionId
        PerpetratorId perpetratorId
        OffsetDateTime preArrestIssuedDate
        OffsetDateTime preArrestDate
        PreArrestStatus status
    }
    class PreApology {
        PreApologyId id
        PreArrestId preArrestId
        PerpetratorId perpetratorId
        Compensation compensation
        ApologyLetter apologyLetter
        OffsetDateTime createdAt
    }
    class Perpetrator {
        PerpetratorId id
        AggregateVersion version
        String firstName
        String lastName
    }
    class Statistic {
        StatisticId id
        AggregateVersion version
        Int totalCrimesPrevented
    }
    class AuditEntry {
        AuditEntryId id
        String eventType
        String payload
        OffsetDateTime recordedAt
    }

    Vision ..> Perpetrator: references
    PreArrest ..> Vision: references
    PreArrest ..> Perpetrator: references
    PreApology ..> PreArrest: references
    PreApology ..> Perpetrator: references
```

## Database Schema

```mermaid
erDiagram
    perpetrator {
        uuid id PK
        bigint version
        varchar first_name
        varchar last_name
    }
    vision {
        uuid id PK
        bigint version
        uuid perpetrator_id FK
        varchar crime_type
        timestamptz foreseen_at
    }
    pre_arrest {
        uuid id PK
        bigint version
        uuid vision_id FK
        uuid perpetrator_id FK
        varchar status
        timestamptz pre_arrest_issued_date
        timestamptz pre_arrest_date "nullable"
    }
    pre_apology {
        uuid id PK
        uuid pre_arrest_id FK
        uuid perpetrator_id FK
        decimal base_amount
        decimal jetpack_fuel_deduction
        decimal halo_rental_fee
        decimal net_payout
        varchar apology_text
        timestamptz created_at
    }
    statistic {
        uuid id PK
        bigint version
        int total_crimes_prevented
    }
    audit_log {
        uuid id PK
        varchar event_type
        json payload
        timestamptz recorded_at
    }
    outbox {
        uuid id PK
        varchar event_class
        json event
        varchar status
        timestamptz created_at
        timestamptz processed_at "nullable"
    }
    inbox {
        uuid id PK
        varchar consumer_group PK
        timestamptz processed_at
    }

    perpetrator ||--o{ vision: ""
    perpetrator ||--o{ pre_arrest: ""
    perpetrator ||--o{ pre_apology: ""
    vision ||--o{ pre_arrest: ""
    pre_arrest ||--o{ pre_apology: ""
```

## Architecture & Flow

### Onion Architecture

The project follows the **Onion Architecture** pattern, ensuring that the core domain is independent of external
concerns. This is enforced using the project's own stereotype annotations (`org.example.precrime.stereotype`) and
**ArchUnit**.

```mermaid
flowchart TD
    subgraph Infrastructure["Infrastructure Ring"]
        direction TB
        Rest["@RestController (Facade)"]
        RepoImpl["jOOQ / SQL (Persistence)"]
        Kafka["Kafka / Messaging (Integration)"]
        Security["Spring Security (Security)"]
    end

    subgraph Application["Application Ring"]
        direction TB
        AppService["@ApplicationService (Orchestration)"]
        EventHandler["@DomainEventHandler (Side Effects)"]
    end

    subgraph Domain["Domain Ring"]
        direction TB
        AR["@Aggregate"]
        VO["@ValueObject"]
        DE["@DomainEvent"]
        Rep["@Repository (Interface)"]
        InfraSvc["@InfrastructureService (Technical Service Port)"]
        Fact["@Factory"]
        DomSvc["@DomainService"]
    end

    Infrastructure --> Application
    Application --> Domain
    Infrastructure -.->|Implements Interfaces| Domain
```

### Event Flow

The following sequence diagram illustrates the event-driven flow between aggregates:

```mermaid
sequenceDiagram
    participant P as Vision (Precog)
    participant O as Outbox (DB)
    participant K as Kafka (Event Bus)
    participant L as Pre-Arrest (Law)
    participant A as Pre-Apology
    participant S as Statistic
    Note over P: Crime Foreseen
    P ->> O: CrimeForeseenEvent persisted in same transaction
    O ->> K: Relay CrimeForeseenEvent
    K -->> L: Consume CrimeForeseenEvent (creates Pre-Arrest as PENDING)

    alt Confirmed
        L ->> O: PreArrestExecutedEvent persisted in same transaction
        O ->> K: Relay PreArrestExecutedEvent
        K -->> L: Consume PreArrestExecutedEvent (application handler)
        L ->> S: Record Prevention (Stats)
        L ->> A: Generate Apology & Billing
        A ->> O: PreApologyIssuedEvent persisted in same transaction
        O ->> K: Relay PreApologyIssuedEvent
    else Cancelled
        L ->> O: PreArrestCancelledEvent persisted in same transaction
        O ->> K: Relay PreArrestCancelledEvent
    end
    Note over K: All events are also consumed by the audit service (separate consumer group, inbox-deduplicated)
```

## Maven Modules

- `pre-crime-parent`: Root aggregator POM (Spring Boot parent, shared version properties).
- `pre-crime-stereotype`: DDD/Onion stereotype annotations and marker interfaces.
- `pre-crime-arch-rules`: Reusable ArchUnit rule definitions for the project's DDD/Onion stereotypes.
- `pre-crime-service`: Spring Boot backend (domain, application, infrastructure); packaged as `pre-crime-app.jar`.
- `pre-crime-gui`: Angular frontend (directory `pre-crime-gui/`, npm package `pre-crime-gui`; Maven `pom` wrapper, built
  with Yarn/Angular).

## Technical Stack

| Component            | Technology                               |
|----------------------|------------------------------------------|
| **Backend**          | Kotlin 2.5.0, Java 25, Spring Boot 4.2.0 |
| **Frontend**         | Angular 22, TypeScript, Vanilla CSS      |
| **Persistence**      | PostgreSQL 18, jOOQ, Flyway              |
| **Messaging**        | Kafka 4.3.1                              |
| **Testing**          | JUnit 5, ArchUnit, AssertJ, MockK        |
| **Code Quality**     | ktlint                                   |
| **Containerization** | Docker Compose                           |

## Building and Running

### Prerequisites

- Java 25+
- Node.js (v22+)
- Yarn 1.22+ (`corepack enable` uses the version pinned in `pre-crime-gui`)
- Docker & Docker Compose

### Infrastructure

Start the database and Kafka:

```bash
cd docker
docker compose up -d
```

### Backend

Run the Spring Boot application (from the repo root):

```bash
./mvnw -pl pre-crime-service spring-boot:run
```

Build/test all modules: `./mvnw verify`

Backend-only tests: `./mvnw -pl pre-crime-service -am test`

Lint: `./mvnw validate` (auto-fix with `./mvnw com.github.gantsign.maven:ktlint-maven-plugin:format`)

### Frontend

The frontend features a "HUD" (Heads-Up Display) aesthetic. Navigate to the `pre-crime-gui` directory and start the dev
server:

```bash
cd pre-crime-gui
yarn install
yarn generate-api
yarn start
```

The UI will be available at `http://localhost:4200` (proxied to `/api` on `localhost:8080`).

Other frontend commands: `yarn build`, `yarn test`, `yarn lint`, and `yarn e2e` (after `yarn e2e:install`).

### Authentication

The API uses server-side sessions with cookie-based CSRF protection instead of HTTP Basic:

- `POST /api/login` with form-encoded `username` and `password` establishes an `HttpOnly`, `Secure`, `SameSite=Lax`
  `JSESSIONID` session cookie.
- State-changing requests must send the CSRF token in the `X-XSRF-TOKEN` header. The token is also exposed in the
  `X-CSRF-TOKEN` response header; Angular caches it and adds the XSRF header automatically for requests to `/api`.
  The `XSRF-TOKEN` cookie is `HttpOnly`, `Secure`, and `SameSite=Strict`, so JavaScript cannot read it.
- `POST /api/logout` invalidates the session.
- Actuator endpoints are authenticated; health checks can use HTTP Basic with the same credentials (for example,
  `curl -u precog:agatha http://localhost:8080/actuator/health`).

Development credentials default to `precog` / `agatha`. Override them with `PRECRIME_SECURITY_USERNAME` and
`PRECRIME_SECURITY_PASSWORD`. Session cookies are marked `Secure` by default; set `PRECRIME_COOKIE_SECURE=false` only
for a local plain-HTTP setup that does not use `localhost`.

## Documentation generated with AsciiDoc and Antora

The `etc/antora` folder contains the developer documentation concerning Onion and DDD principles.

To generate the Antora html documentation just run:

```bash
cd etc/antora/playbooks
npm install
npx antora antora-playbook.yml
```

## Development Conventions

- **Onion Constraints**: Architectural boundaries are enforced by **ArchUnit** (using the stereotype annotations in
  `org.example.precrime.stereotype`) in `ArchitectureTest.kt`.
- **Domain First**: Business logic resides strictly in the `domain` package and should have no dependencies on external
  frameworks (except the stereotype annotations in `org.example.precrime.stereotype`, provided by the
  `pre-crime-stereotype` module).
- **Type-Safe SQL**: All database interactions use **jOOQ**.
- **Reliable Messaging**: Never publish directly to Kafka from the application service. Use `DomainEventPublisher`,
  which persists events to the `outbox` table within the same transaction.
- **OpenAPI First**: The REST API is defined in `openapi.yaml`. Backend controller interfaces and DTOs are generated
  using the `openapi-generator-maven-plugin`.
- **Kotlin Style**: Use idiomatic Kotlin (data classes, expressions, null safety).
- **Kotlin Linting**: Formatting and code style are enforced by **ktlint** through `ktlint-maven-plugin` (bound to the
  Maven `validate` phase and configured in `.editorconfig`). Run `./mvnw validate` to verify (the
  `ktlint:` prefix does not resolve from the root aggregator, as the plugin is declared per-module), or
  `./mvnw com.github.gantsign.maven:ktlint-maven-plugin:format` to auto-fix violations.

