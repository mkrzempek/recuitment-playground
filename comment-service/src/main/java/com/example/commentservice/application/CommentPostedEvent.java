package com.example.commentservice.application;

import org.springframework.modulith.events.Externalized;

import java.util.UUID;

/**
 * Application event emitted when a new comment is accepted as pending moderation.
 *
 * Representing integration intent as a value object keeps contracts explicit and
 * separate from persistence models.
 */
@Externalized("blog.events::comment.posted")
public record CommentPostedEvent(UUID eventId, UUID commentId, String postId, String author, String content) {
}
