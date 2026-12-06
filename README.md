# Compound Spring Boot Blog

A small event-driven blog application consisting of three Spring Boot microservices and a React/Bootstrap web app.

## Components

- `content-service` (8083): PostgreSQL-backed CRUD for blog posts.
- `comment-service` (8081): PostgreSQL-backed comment aggregate, transactional moderation replies, and a durable transactional outbox.
- `moderation-service` (8082): Spring AMQP consumer that validates comment text and returns a validated or blocked event.
- `web-app` (3000): React UI served by Nginx.
- RabbitMQ management UI: <http://localhost:15672> (`guest` / `guest`)

## Event flow

1. `POST /api/comments` creates a comment with status `PENDING` and inserts a `CommentPosted` record into the comment outbox in the same transaction.
2. The outbox publisher sends `CommentPosted` to the `blog.events` topic exchange using routing key `comment.posted`.
3. Moderation consumes `CommentPosted`, checks configurable offending words, and sends `CommentValidated` or `CommentBlocked`.
4. The comment aggregate transaction processes the reply. Valid comments become `PUBLISHED` and a `CommentPublished` outbox record is added; blocked comments become `BLOCKED` with no published event.

Duplicate moderation replies are harmless because moderation can only change a comment while it is `PENDING`.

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

Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` as needed.

## Tests

```bash
mvn test
```

The comment Testcontainers integration test runs against Docker when Docker is available. Individual modules can also be tested with `cd <module> && mvn test`.

## Main REST endpoints

Content service:

- `GET /api/posts`
- `POST /api/posts`
- `GET /api/posts/{id}`
- `PUT /api/posts/{id}`
- `DELETE /api/posts/{id}`

Comment service:

- `POST /api/comments`
- `GET /api/comments`
- `GET /api/comments/{id}`
- `GET /api/comments/post/{postId}`
- `POST /api/posts/{postId}/comments`
- `GET /api/posts/{postId}/comments`