package com.example.contentservice.domain;

import org.jmolecules.event.annotation.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable post domain event.
 *
 * <p>UPDATED events retain both previous and new values so the UI and audit history can
 * explain exactly what changed. The unique post ID/version pair defines event ordering
 * and optimistic concurrency at the persistence boundary.
 */
@DomainEvent
public record PostEvent(
        UUID eventId,
        Long postId,
        long version,
        PostEventType type,
        String title,
        String body,
        String author,
        String previousTitle,
        String previousBody,
        String previousAuthor,
        Instant occurredAt
) {
    public static PostEvent created(Long postId, long version, String title, String body,
                                    String author, Instant occurredAt) {
        return new PostEvent(
                UUID.randomUUID(), postId, version, PostEventType.CREATED,
                title, body, author, null, null, null, occurredAt);
    }

    public static PostEvent updated(Long postId, long version,
                                    String previousTitle, String previousBody, String previousAuthor,
                                    String title, String body, String author, Instant occurredAt) {
        return new PostEvent(
                UUID.randomUUID(), postId, version, PostEventType.UPDATED,
                title, body, author, previousTitle, previousBody, previousAuthor, occurredAt);
    }

    public static PostEvent deleted(Long postId, long version,
                                    String title, String body, String author, Instant occurredAt) {
        return new PostEvent(
                UUID.randomUUID(), postId, version, PostEventType.DELETED,
                title, body, author, null, null, null, occurredAt);
    }

    public static PostEvent rehydrate(UUID eventId, Long postId, long version,
                                      PostEventType type, String title, String body, String author,
                                      String previousTitle, String previousBody, String previousAuthor,
                                      Instant occurredAt) {
        return new PostEvent(
                eventId, postId, version, type, title, body, author,
                previousTitle, previousBody, previousAuthor, occurredAt);
    }

    public PostEvent withPostId(Long postId) {
        return new PostEvent(
                eventId, postId, version, type, title, body, author,
                previousTitle, previousBody, previousAuthor, occurredAt);
    }
}
