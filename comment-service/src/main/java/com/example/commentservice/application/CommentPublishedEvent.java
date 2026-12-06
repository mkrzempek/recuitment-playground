package com.example.commentservice.application;

import java.util.UUID;

/**
 * Application event emitted once moderation approves a comment.
 *
 * This explicit event models a domain-relevant state transition and enables
 * external subscribers without coupling to internal entities.
 */
public record CommentPublishedEvent(UUID commentId, String postId, String author, String content) {
}
