package com.example.commentservice.application;

import java.util.UUID;

/**
 * Application event emitted when a new comment is accepted as pending moderation.
 *
 * Representing integration intent as a value object keeps contracts explicit and
 * separate from persistence models.
 */
public record CommentPostedEvent(UUID eventId, UUID commentId, String postId, String author, String content) {
}
