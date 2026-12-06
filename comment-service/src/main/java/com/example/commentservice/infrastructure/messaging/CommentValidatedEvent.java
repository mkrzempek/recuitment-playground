package com.example.commentservice.infrastructure.messaging;

import java.util.UUID;

/**
 * Infrastructure DTO for approved moderation replies.
 *
 * This wire contract is intentionally separate from domain entities so broker
 * messages can evolve without breaking aggregate internals.
 */
public record CommentValidatedEvent(UUID commentId) {
}
