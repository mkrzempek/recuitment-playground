# Compound Spring Boot Blog

A small event-driven blog application consisting of three Spring Boot microservices and a React/Bootstrap web app.

## DDD + onion architecture map (for beginners)

Each Spring service is split into **API**, **application**, **domain**, and **infrastructure** layers:

- **domain**: aggregates, value objects, and repository abstractions with business language.
  - Why: DDD keeps core rules independent from frameworks so rules are easier to test and evolve.
- **application**: use-case orchestration and transaction boundaries.
  - Why: this layer coordinates workflows (load aggregate, call domain behavior, persist, emit integration intent) without placing orchestration in controllers.
- **api**: REST controllers and HTTP error mapping.
  - Why: transport-specific concerns stay at the edge and do not leak into domain code.
- **infrastructure**: JPA and RabbitMQ adapters (queues, listeners, and event externalization).
  - Why: external technology changes should affect outer layers, not business rules.

Layer boundaries are enforced in tests with **Spring Modulith module declarations** and
`OnionArchitectureTest` in each microservice, so forbidden layer dependencies fail the build.

### Why aggregate transaction boundaries matter here

In `comment-service`, `Comment` is the aggregate root. New comments are saved with `PENDING` status and Spring Modulith registers a `CommentPostedEvent` in the same transaction. Moderation replies update the same aggregate transactionally to `PUBLISHED` or `BLOCKED`. This prevents partial updates and demonstrates the core DDD idea that one aggregate controls consistency inside its boundary.

## Components

- `content-service` (8083): PostgreSQL-backed CRUD for blog posts.
- `comment-service` (8081): PostgreSQL-backed comment aggregate, transactional moderation replies, and Spring Modulith event publication registry.
- `moderation-service` (8082): Spring AMQP consumer that validates comment text and returns a validated or blocked event.
- `web-app` (3000): React UI served by Nginx.
- RabbitMQ management UI: <http://localhost:15672> (`guest` / `guest`)

## Event flow

1. `POST /api/comments` creates a comment with status `PENDING` and registers `CommentPostedEvent` in Spring Modulith's event publication registry in the same transaction.
2. Spring Modulith externalizes `CommentPostedEvent` to RabbitMQ after transaction commit.
3. Moderation consumes `CommentPosted`, checks configurable offending words, and sends `CommentValidated` or `CommentBlocked`.
4. The comment aggregate transaction processes the reply. Valid comments become `PUBLISHED` and register `CommentPublishedEvent`; blocked comments become `BLOCKED` with no published event.

Duplicate moderation replies are harmless because moderation can only change a comment while it is `PENDING`.

Moderation replies are also deduplicated durably. The posted event carries a stable
`eventId`; approved and blocked replies derive a deterministic reply `eventId`.
The comment service stores reply IDs in `moderation_reply_inbox`. A unique database
constraint plus the aggregate state check make repeated deliveries harmless even across
process restarts or broker redeliveries.

Comment and moderation services use Spring AMQP/RabbitMQ exclusively. Comment events
use the `blog.events` topic exchange; moderation replies use routing keys
`comment.validated` and `comment.blocked`.

## Start with Docker Compose

Requirements: Docker Compose.

```bash
docker compose up --build
```

Open <http://localhost:3000>. RabbitMQ management is available at <http://localhost:15672>.

Stop and remove containers and volumes:

```bash
docker compose down -v
```

## Run locally

Requirements: Java 17, Maven, PostgreSQL, and RabbitMQ.

Create PostgreSQL databases `commentdb` and `contentdb`, start RabbitMQ, then run:

```bash
cd comment-service && mvn spring-boot:run
cd moderation-service && mvn spring-boot:run
cd content-service && mvn spring-boot:run
cd web-app && npm install && npm run dev
```

The development server runs at <http://localhost:3000> and proxies API requests
to the content and comment services.

Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` as needed.

## Tests

```bash
mvn test
```

The comment Testcontainers integration test runs against Docker when Docker is available. Individual modules can also be tested with `cd <module> && mvn test`.

## GitHub Actions CI

The `.github/workflows/ci.yml` pipeline runs on pushes and pull requests:

- builds and verifies all Maven modules with Java 17
- runs Testcontainers/PostgreSQL/RabbitMQ integration tests
- builds the React application with Node 20
- generates and uploads Spring Modulith documentation
- builds and smoke-tests the full Docker Compose stack

For pushes to `main` or `master`, the Java job also packages the generated
`target/modulith-docs` output into a GitHub Pages site. Enable **GitHub Pages**
with the **GitHub Actions** source in repository Settings before the first deployment.

The CI conversion turns AsciiDoc into HTML and PlantUML diagrams into SVG,
so the published documentation opens directly in a browser.

### Modulith event testing

The comment application module tests verify published domain events with
`AssertablePublishedEvents`, including `CommentPostedEvent` for creation and
`CommentPublishedEvent` for approved moderation. The integration test also exposes
Spring Modulith's `CompletedEventPublications` and `IncompleteEventPublications`
services so publication registry behavior can be tested independently from AMQP delivery.

## Modulith documentation

Each microservice has a `ModulithDocumentationTest` that uses Spring Modulith's
`Documenter` to generate:

- an overview PlantUML component diagram
- individual module component diagrams
- Application Module Canvases
- an aggregate `all-docs.adoc`

Run `mvn test` in a service, for example:

```bash
cd comment-service
mvn -Dtest=ModulithDocumentationTest test
```

Generated files are written relative to the service module under
`target/modulith-docs/`.

## Main REST endpoints

Content service:

- `GET /api/posts`
- `POST /api/posts`
- `GET /api/posts/{id}`
- `PUT /api/posts/{id}`
- `DELETE /api/posts/{id}`
- `GET /api/posts/{id}/history`

Comment service:

- `POST /api/comments`
- `GET /api/comments`
- `GET /api/comments/{id}`
- `GET /api/comments/post/{postId}`
- `POST /api/posts/{postId}/comments`
- `GET /api/posts/{postId}/comments`