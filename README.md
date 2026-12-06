# Compound Spring Boot Blog

A three-service Spring Boot application with a React/Bootstrap UI, PostgreSQL persistence,
RabbitMQ messaging, Spring Modulith boundaries, and architecture tests.

## Services

| Service | Port | Responsibility |
|---|---:|---|
| `content-service` | 8083 | Post CQRS and event-sourced post history |
| `comment-service` | 8081 | Comment aggregate, moderation saga, and deduplication |
| `moderation-service` | 8082 | Comment moderation policy and moderation replies |
| `web-app` | 3000 | React UI served by Nginx |
| PostgreSQL | 5432 | Service databases |
| RabbitMQ | 5672 / 15672 | AMQP messaging and management UI |

## Architecture

Each Java service follows onion/DDD layering:

- **domain** contains aggregates, value objects, domain policies, and repository ports.
- **application** coordinates use cases, transactions, commands, views, and outbound ports.
- **api** contains REST controllers and HTTP-specific DTOs.
- **infrastructure** contains JPA, Spring Data, RabbitMQ, messaging configuration, and adapters.

Dependencies point inward. `api` depends on `application`, `application` depends on `domain`,
and `infrastructure` implements application/domain ports. Domain code does not depend on Spring,
JPA, JSON, or RabbitMQ.

Spring Modulith declares module boundaries with `package-info.java`. Each service has an
`OnionArchitectureTest` that calls `ApplicationModules.verify()` so forbidden package
dependencies fail the build.

Main design patterns used in the repository:

- **Domain model**: `Comment` protects its lifecycle and moderation transitions.
- **Transaction script**: application services coordinate aggregate operations and repositories.
- **Repository/adapter**: domain interfaces are implemented by JPA infrastructure adapters.
- **CQRS**: post reads and history queries are separate from event-appending write operations.
- **Event sourcing**: posts are restored exclusively by replaying `post_events`.
- **Transactional event registry**: comment domain events are persisted by Spring Modulith.
- **Saga/choreography**: comment moderation is coordinated with independent replies.
- **Inbox/deduplication**: moderation replies are recorded once in `moderation_reply_inbox`.
- **Event externalization**: external integration events are annotated with `@Externalized`.

## Event-sourced posts

`content-service` no longer stores the authoritative current post state in a `posts` table.
The `post_events` table is the source of truth. Supported events are:

- `CREATED`
- `UPDATED`
- `DELETED`

The aggregate is rehydrated by replaying events in ascending version order. The write side
appends events with a unique `(post_id, version)` constraint. The read side can replay events
to return the current state and exposes an audit history endpoint:

- `GET /api/posts/{id}/history`

The UI supports creating, editing, deleting, and reviewing post history.

## Comment moderation flow

`comment-service` owns the comment aggregate. A comment starts in `PENDING`, is sent to
moderation, and can become `PUBLISHED` or `BLOCKED`.

1. `POST /api/comments` saves the comment and publishes `CommentPostedEvent`.
2. Spring Modulith stores the event in its JDBC event-publication registry in the same database transaction.
3. The AMQP externalizer sends the event to `blog.events` with routing key `comment.posted`.
4. `moderation-service` validates `CommentText` through `CommentModerationPolicy`.
5. It externalizes `CommentValidatedEvent` or `CommentBlockedEvent`.
6. `comment-service` converts the reply into `ModerationDecision` and applies it to the aggregate.
7. A valid comment becomes `PUBLISHED` and publishes `CommentPublishedEvent`; a blocked comment becomes `BLOCKED`.

Duplicate replies are handled durably. Reply `eventId` values are stable/deterministic, and
`moderation_reply_inbox` gives the comment aggregate a unique processed-event key. The
aggregate state also only changes while it is `PENDING`, making duplicate deliveries harmless.

## Spring Modulith

Spring Modulith is used in the following areas:

- module declarations and onion-boundary verification
- generated C4/PlantUML component diagrams and Application Module Canvases
- the transactional JDBC event-publication registry
- AMQP event externalization through `@Externalized`
- `AssertablePublishedEvents` application-module tests
- `CompletedEventPublications` and `IncompleteEventPublications` integration support

Comment events use:

```text
CommentPostedEvent       -> blog.events / comment.posted
CommentPublishedEvent    -> blog.events / comment.published
CommentValidatedEvent    -> blog.events / comment.validated
CommentBlockedEvent      -> blog.events / comment.blocked
```

## AMQP

RabbitMQ is the only messaging transport. The AMQP topology is defined by the infrastructure
packages and uses the `blog.events` topic exchange.

AMQP listeners translate broker payloads into application commands or decisions. They do not
contain moderation policy or comment lifecycle rules.

Spring Modulith externalizes comment and moderation application events after the transaction
commits. The event publication registry retains incomplete publications for retry and records
completed publications.

## React architecture

The web app uses presentation components and JavaScript service modules:

- `components/PostList`, `PostForm`, `PostHistory`
- `components/CommentForm`, `CommentList`
- `services/postService.js`
- `services/commentService.js`
- `App.jsx` coordinates state and use-case calls

`api.js` is the transport-level fetch client. Components do not call it directly.

The UI supports:

- creating and deleting posts
- editing post fields
- viewing event-sourced post history
- reading posts and comments
- creating comments
- displaying comment moderation status and reason

## Running with Docker Compose

Requirements: Docker with Compose support.

```bash
docker compose up --build
```

Open <http://localhost:3000>. The RabbitMQ management UI is at
<http://localhost:15672> (`guest` / `guest`).

Stop and remove containers and volumes:

```bash
docker compose down -v
```

## Running locally

Requirements: Java 17, Maven, PostgreSQL, RabbitMQ, and Node 20.

Create the `commentdb` and `contentdb` PostgreSQL databases, then start:

```bash
cd comment-service && mvn spring-boot:run
cd moderation-service && mvn spring-boot:run
cd content-service && mvn spring-boot:run
cd web-app && npm install && npm run dev
```

Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
`SPRING_DATASOURCE_PASSWORD`, and `SPRING_RABBITMQ_*` when local defaults do not match.

## Testing

Run the full Maven reactor:

```bash
./mvnw test
```

Run one service:

```bash
cd comment-service
./mvnw test
```

Test types include:

- domain unit tests
- Mockito application/use-case tests
- Spring Modulith `@ApplicationModuleTest` event assertions
- onion architecture verification with `ApplicationModules.verify()`
- PostgreSQL/RabbitMQ Testcontainers integration tests
- Spring Modulith documentation tests

Use Docker Desktop or Docker Engine with a Linux container backend for Testcontainers.

## Modulith documentation

Each service has a `ModulithDocumentationTest` that generates:

- C4/PlantUML overview and module component diagrams
- Application Module Canvases
- an aggregate `all-docs.adoc`

Generate all service documents:

```bash
./mvnw -pl comment-service,content-service,moderation-service \
  -Dtest=ModulithDocumentationTest test
```

Output is written under `target/modulith-docs/` in each service.

CI converts AsciiDoc to HTML and PlantUML diagrams to SVG, then packages the browser-ready
documentation for GitHub Pages on pushes to `main` or `master`.

## GitHub Actions CI

`.github/workflows/ci.yml` runs on pushes and pull requests:

- Java 17 Maven verification
- PostgreSQL and RabbitMQ GitHub Actions services
- Docker/Testcontainers integration tests
- Node 20 React build
- Spring Modulith documentation generation
- Docker Compose build and actuator health smoke tests
- Maven reports and Modulith documentation artifacts
- GitHub Pages deployment for default-branch pushes

Pages requires **GitHub Actions** as the Pages source in repository Settings.

## REST endpoints

### Content service

- `GET /api/posts`
- `POST /api/posts`
- `GET /api/posts/{id}`
- `PUT /api/posts/{id}`
- `DELETE /api/posts/{id}`
- `GET /api/posts/{id}/history`

### Comment service

- `POST /api/comments`
- `GET /api/comments`
- `GET /api/comments/{id}`
- `GET /api/comments/post/{postId}`
- `POST /api/posts/{postId}/comments`
- `GET /api/posts/{postId}/comments`
