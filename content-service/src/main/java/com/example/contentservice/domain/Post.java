package com.example.contentservice.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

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
    private long version;
    private final List<PostEvent> uncommittedEvents = new ArrayList<>();

    private Post(Long id, String title, String body, String author, Instant createdAt,
                 Instant updatedAt, long version) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.author = author;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static Post createNew(String title, String body, String author) {
        validate(title, body, author);
        Instant now = Instant.now();
        Post post = new Post(null, title.trim(), body.trim(), author.trim(), now, now, 1);
        post.uncommittedEvents.add(PostEvent.created(
                null, 1, post.title, post.body, post.author, now));
        return post;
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
        return new Post(id, title.trim(), body.trim(), author.trim(), createdAt, updatedAt, 0);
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

    public boolean update(String title, String body, String author) {
        validate(title, body, author);
        String nextTitle = title.trim();
        String nextBody = body.trim();
        String nextAuthor = author.trim();
        if (this.title.equals(nextTitle)
                && this.body.equals(nextBody)
                && this.author.equals(nextAuthor)) {
            return false;
        }
        Instant now = Instant.now();
        uncommittedEvents.add(PostEvent.updated(
                id, ++version,
                this.title, this.body, this.author,
                nextTitle, nextBody, nextAuthor, now));
        this.title = nextTitle;
        this.body = nextBody;
        this.author = nextAuthor;
        updatedAt = now;
        return true;
    }

    public void markDeleted() {
        Instant now = Instant.now();
        uncommittedEvents.add(PostEvent.deleted(
                id, ++version, title, body, author, now));
    }

    public static Post rehydrateFromEvents(Long id, List<PostEvent> events,
                                           Post fallbackPost) {
        if (events.isEmpty()) {
            return fallbackPost;
        }
        Post post = null;
        for (PostEvent event : events) {
            switch (event.type()) {
                case CREATED -> {
                    Instant now = event.occurredAt();
                    post = new Post(
                            id, event.title(), event.body(), event.author(),
                            now, now, event.version());
                }
                case UPDATED -> {
                    if (post != null) {
                        post.title = event.title();
                        post.body = event.body();
                        post.author = event.author();
                        post.updatedAt = event.occurredAt();
                        post.version = event.version();
                    }
                }
                case DELETED -> {
                    if (post != null) {
                        post.version = event.version();
                        post.updatedAt = event.occurredAt();
                    }
                }
            }
        }
        return post;
    }

    public boolean isDeleted(List<PostEvent> events) {
        return events.stream().anyMatch(event ->
                event.type() == PostEventType.DELETED
                        && event.version() == version);
    }

    public List<PostEvent> getUncommittedEvents() {
        return List.copyOf(uncommittedEvents);
    }

    public void clearUncommittedEvents() {
        uncommittedEvents.clear();
    }

    public void assignId(Long id) {
        if (this.id != null || id == null) {
            return;
        }
        this.id = id;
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

    public long getVersion() {
        return version;
    }
}
