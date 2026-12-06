package com.example.contentservice.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate root for a blog post within the content context.
 *
 * <p>The aggregate validates post fields and emits immutable CREATED, UPDATED, and DELETED
 * events. State is reconstructed through replay rather than loaded from a mutable post table.
 */
@AggregateRoot
public class Post {
    private Long id;

    private String title;

    private String body;

    private String author;

    private Instant createdAt;

    private Instant updatedAt;
    private long version;
    private boolean deleted;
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
        this.deleted = false;
    }

    public static Post createNew(String title, String body, String author) {
        validate(title, body, author);
        Instant now = Instant.now();
        Post post = new Post(null, title.trim(), body.trim(), author.trim(), now, now, 1);
        post.uncommittedEvents.add(PostEvent.created(
                null, 1, post.title, post.body, post.author, now));
        return post;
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
        if (deleted) {
            throw new IllegalStateException("Deleted posts cannot be updated");
        }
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
        if (deleted) {
            return;
        }
        Instant now = Instant.now();
        uncommittedEvents.add(PostEvent.deleted(
                id, ++version, title, body, author, now));
        deleted = true;
        updatedAt = now;
    }

    public static Post rehydrateFromEvents(Long id, List<PostEvent> events) {
        if (events.isEmpty()) {
            throw new IllegalArgumentException("Post has no event stream: " + id);
        }
        Post post = null;
        for (PostEvent event : events) {
            if (!event.postId().equals(id)) {
                throw new IllegalArgumentException("Event belongs to a different post: " + id);
            }
            switch (event.type()) {
                case CREATED -> {
                    if (post != null) {
                        throw new IllegalStateException("Post cannot have multiple CREATED events");
                    }
                    post = new Post(
                            id, event.title(), event.body(), event.author(),
                            event.occurredAt(), event.occurredAt(), event.version());
                }
                case UPDATED -> {
                    if (post != null) {
                        if (post.deleted) {
                            throw new IllegalStateException("Cannot update a deleted post");
                        }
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
                        post.deleted = true;
                    }
                }
            }
        }
        if (post == null) {
            throw new IllegalStateException("Post event stream has no CREATED event: " + id);
        }
        return post;
    }

    public boolean isDeleted() {
        return deleted;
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
        for (int i = 0; i < uncommittedEvents.size(); i++) {
            PostEvent event = uncommittedEvents.get(i);
            uncommittedEvents.set(i, event.withPostId(id));
        }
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
