package com.example.commentservice.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Outbox aggregate used for reliable integration publishing.
 *
 * The outbox pattern is used to keep database state changes and event emission
 * consistent across process boundaries.
 */
public class OutboxEvent {
    private UUID id;

    private UUID aggregateId;

    private String eventType;

    private String payload;

    private Instant createdAt;

    private Instant publishedAt;

    private OutboxEvent(UUID id, UUID aggregateId, String eventType, String payload,
                        Instant createdAt, Instant publishedAt) {
        this.id = id;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = createdAt;
        this.publishedAt = publishedAt;
    }

    public OutboxEvent(UUID aggregateId, String eventType, String payload) {
        if (aggregateId == null) {
            throw new IllegalArgumentException("aggregateId is required");
        }
        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException("eventType is required");
        }
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("payload is required");
        }
        this.id = UUID.randomUUID();
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public static OutboxEvent rehydrate(UUID id, UUID aggregateId, String eventType, String payload,
                                        Instant createdAt, Instant publishedAt) {
        if (id == null || aggregateId == null) {
            throw new IllegalArgumentException("id and aggregateId are required");
        }
        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException("eventType is required");
        }
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("payload is required");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        return new OutboxEvent(id, aggregateId, eventType, payload, createdAt, publishedAt);
    }

    public void markPublished() {
        this.publishedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAggregateId() {
        return aggregateId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
