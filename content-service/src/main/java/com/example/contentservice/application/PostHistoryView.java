package com.example.contentservice.application;

import com.example.contentservice.domain.PostEvent;

import java.time.Instant;
import java.util.UUID;

public record PostHistoryView(
        UUID eventId,
        long version,
        String type,
        String title,
        String body,
        String author,
        String previousTitle,
        String previousBody,
        String previousAuthor,
        Instant occurredAt
) {
    public static PostHistoryView from(PostEvent event) {
        return new PostHistoryView(
                event.eventId(),
                event.version(),
                event.type().name(),
                event.title(),
                event.body(),
                event.author(),
                event.previousTitle(),
                event.previousBody(),
                event.previousAuthor(),
                event.occurredAt()
        );
    }
}
