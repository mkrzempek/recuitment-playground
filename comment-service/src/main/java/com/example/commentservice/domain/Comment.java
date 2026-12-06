package com.example.commentservice.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root representing a blog comment lifecycle.
 *
 * DDD uses aggregates to guard transaction boundaries. A comment is created as PENDING and
 * can transition only once to PUBLISHED or BLOCKED. Duplicate moderation decisions are ignored
 * by the aggregate and the service-level moderation inbox.
 */
@AggregateRoot
public class Comment {
    private UUID id;

    private String postId;

    private String author;

    private String content;

    private CommentStatus status;

    private String moderationReason;

    private Instant createdAt;

    private Instant updatedAt;

    private Long version;

    private Comment(UUID id, String postId, String author, String content, CommentStatus status,
                    String moderationReason, Instant createdAt, Instant updatedAt, Long version) {
        this.id = id;
        this.postId = postId;
        this.author = author;
        this.content = content;
        this.status = status;
        this.moderationReason = moderationReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static Comment add(UUID id, String postId, String author, String content) {
        validatePostId(postId);
        validateAuthor(author);
        validateContent(content);
        Instant now = Instant.now();
        return new Comment(
                id == null ? UUID.randomUUID() : id,
                postId.trim(),
                author.trim(),
                content.trim(),
                CommentStatus.PENDING,
                null,
                now,
                now,
                null
        );
    }

    public static Comment rehydrate(UUID id, String postId, String author, String content,
                                    CommentStatus status, String moderationReason,
                                    Instant createdAt, Instant updatedAt, Long version) {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        validatePostId(postId);
        validateAuthor(author);
        validateContent(content);
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("timestamps are required");
        }
        return new Comment(id, postId.trim(), author.trim(), content.trim(), status,
                moderationReason, createdAt, updatedAt, version);
    }

    private static void validatePostId(String postId) {
        if (postId == null || postId.isBlank()) {
            throw new IllegalArgumentException("postId is required");
        }
    }

    private static void validateAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("author is required");
        }
    }

    private static void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("content is required");
        }
    }

    public boolean publish() {
        if (status != CommentStatus.PENDING) {
            return false;
        }
        status = CommentStatus.PUBLISHED;
        moderationReason = null;
        touch();
        return true;
    }

    public boolean block(String reason) {
        if (status != CommentStatus.PENDING) {
            return false;
        }
        status = CommentStatus.BLOCKED;
        moderationReason = reason == null || reason.isBlank()
                ? "Comment contains offending content"
                : reason;
        touch();
        return true;
    }

    private void touch() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getPostId() {
        return postId;
    }

    public String getAuthor() {
        return author;
    }

    public String getContent() {
        return content;
    }

    public CommentStatus getStatus() {
        return status;
    }

    public String getModerationReason() {
        return moderationReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
