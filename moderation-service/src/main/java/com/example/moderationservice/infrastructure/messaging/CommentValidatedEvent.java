package com.example.moderationservice.infrastructure.messaging;

import java.util.UUID;

/**
 * Outgoing broker DTO for approved comments.
 *
 * This separate contract clarifies inter-service communication and prevents tight
 * coupling to comment-service persistence model.
 */
public record CommentValidatedEvent(UUID eventId, UUID commentId) {
}
