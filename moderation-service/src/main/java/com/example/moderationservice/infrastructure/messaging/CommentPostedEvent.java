package com.example.moderationservice.infrastructure.messaging;

import java.util.UUID;

/**
 * Incoming broker DTO representing a posted comment awaiting moderation.
 *
 * Using a dedicated DTO keeps message contracts explicit and independent from any
 * internal entity design.
 */
public record CommentPostedEvent(UUID eventId, UUID commentId, String postId, String author, String content) {
}
