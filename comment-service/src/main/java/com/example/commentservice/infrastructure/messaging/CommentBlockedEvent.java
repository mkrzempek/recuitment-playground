package com.example.commentservice.infrastructure.messaging;

import java.util.UUID;

/**
 * Infrastructure DTO for blocked moderation replies.
 *
 * Keeping wire-format records in infrastructure avoids polluting domain with
 * broker-specific serialization concerns.
 */
public record CommentBlockedEvent(UUID commentId, String reason) {
}
