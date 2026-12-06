package com.example.commentservice.application;

import org.springframework.modulith.events.Externalized;
import org.jmolecules.event.annotation.DomainEvent;

import java.util.UUID;

/**
 * Application event emitted once moderation approves a comment.
 *
 * This explicit event models a domain-relevant state transition and enables external subscribers
 * without coupling to internal entities. It is emitted only for comments that leave PENDING
 * and successfully become PUBLISHED.
 */
@Externalized("blog.events::comment.published")
@DomainEvent
public record CommentPublishedEvent(UUID commentId, String postId, String author, String content) {
}
