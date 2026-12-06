package com.example.moderationservice.infrastructure.messaging;

import java.util.UUID;

/**
 * Outgoing broker DTO for blocked comments.
 *
 * Infrastructure-level event records isolate wire contracts from policy
 * implementation and simplify adapter testing.
 */
public record CommentBlockedEvent(UUID eventId, UUID commentId, String reason) {
}
