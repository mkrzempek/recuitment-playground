package com.example.commentservice.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "comments")
/**
 * Aggregate root representing a blog comment lifecycle.
 *
 * DDD uses aggregates to guard transaction boundaries; all status transitions are
 * validated here so invariants remain consistent.
 */
public class Comment {
    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "post_id", nullable = false)
    private String postId;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false, length = 5000)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CommentStatus status;

    @Column(name = "moderation_reason", length = 1000)
    private String moderationReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    protected Comment() {
    }

    private Comment(UUID id, String postId, String author, String content) {
        this.id = id;
        this.postId = postId;
        this.author = author;
        this.content = content;
        this.status = CommentStatus.PENDING;
    }

    public static Comment add(UUID id, String postId, String author, String content) {
        if (postId == null || postId.isBlank()) {
            throw new IllegalArgumentException("postId is required");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("author is required");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("content is required");
        }
        return new Comment(id == null ? UUID.randomUUID() : id, postId.trim(),
                author.trim(), content.trim());
    }

    public boolean publish() {
        if (status != CommentStatus.PENDING) {
            return false;
        }
        status = CommentStatus.PUBLISHED;
        moderationReason = null;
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
        return true;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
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

    @JsonProperty("authorName")
    public String getAuthorName() {
        return author;
    }

    public String getContent() {
        return content;
    }

    @JsonProperty("text")
    public String getText() {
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
