package com.example.commentservice.application;

import java.util.UUID;

/**
 * Result command returned by moderation context to comment context.
 *
 * A dedicated decision object decouples reply transport from aggregate mutation
 * logic, improving clarity and idempotent handling.
 */
public record ModerationDecision(UUID eventId, UUID commentId, String reason, boolean blocked) {
}
