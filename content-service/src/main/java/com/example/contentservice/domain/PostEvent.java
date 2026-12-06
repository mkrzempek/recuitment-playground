package com.example.contentservice.domain;

import java.time.Instant;
import java.util.UUID;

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
