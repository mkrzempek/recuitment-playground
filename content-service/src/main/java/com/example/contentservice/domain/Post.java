package com.example.contentservice.domain;

import java.time.Instant;

/**
 * Aggregate root for a blog post within the content context.
 *
 * Even in simple CRUD examples, aggregate encapsulation demonstrates where
 * invariants and state changes should live in DDD.
 */
public class Post {
    private Long id;

    private String title;

    private String body;

    private String author;

    private Instant createdAt;

    private Instant updatedAt;

    private Post(Long id, String title, String body, String author, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.author = author;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Post createNew(String title, String body, String author) {
        validate(title, body, author);
        Instant now = Instant.now();
        return new Post(null, title.trim(), body.trim(), author.trim(), now, now);
    }

    public static Post rehydrate(Long id, String title, String body, String author,
                                 Instant createdAt, Instant updatedAt) {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        validate(title, body, author);
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("timestamps are required");
        }
        return new Post(id, title.trim(), body.trim(), author.trim(), createdAt, updatedAt);
    }

    private static void validate(String title, String body, String author) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("body is required");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("author is required");
        }
    }

    public void update(String title, String body, String author) {
        validate(title, body, author);
        this.title = title.trim();
        this.body = body.trim();
        this.author = author.trim();
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getAuthor() {
        return author;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
