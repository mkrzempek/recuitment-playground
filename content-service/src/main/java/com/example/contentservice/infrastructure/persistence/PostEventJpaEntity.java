package com.example.contentservice.infrastructure.persistence;

import com.example.contentservice.domain.PostEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "post_events",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_post_events_post_version",
                columnNames = {"post_id", "version"})
)
@org.jmolecules.ddd.annotation.Entity
public class PostEventJpaEntity {
    @Id
    @Column(name = "event_id", columnDefinition = "uuid")
    private UUID eventId;

    @Column(name = "post_id", nullable = false)
    private Long postId;

    @Column(nullable = false)
    private long version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostEventType type;

    @Column(length = 255)
    private String title;

    @Column(length = 10000)
    private String body;

    @Column(length = 255)
    private String author;

    @Column(name = "previous_title", length = 255)
    private String previousTitle;

    @Column(name = "previous_body", length = 10000)
    private String previousBody;

    @Column(name = "previous_author", length = 255)
    private String previousAuthor;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected PostEventJpaEntity() {
    }

    public PostEventJpaEntity(UUID eventId, Long postId, long version, PostEventType type,
                              String title, String body, String author,
                              String previousTitle, String previousBody, String previousAuthor,
                              Instant occurredAt) {
        this.eventId = eventId;
        this.postId = postId;
        this.version = version;
        this.type = type;
        this.title = title;
        this.body = body;
        this.author = author;
        this.previousTitle = previousTitle;
        this.previousBody = previousBody;
        this.previousAuthor = previousAuthor;
        this.occurredAt = occurredAt;
    }

    public UUID getEventId() { return eventId; }
    public Long getPostId() { return postId; }
    public long getVersion() { return version; }
    public PostEventType getType() { return type; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getAuthor() { return author; }
    public String getPreviousTitle() { return previousTitle; }
    public String getPreviousBody() { return previousBody; }
    public String getPreviousAuthor() { return previousAuthor; }
    public Instant getOccurredAt() { return occurredAt; }
}
