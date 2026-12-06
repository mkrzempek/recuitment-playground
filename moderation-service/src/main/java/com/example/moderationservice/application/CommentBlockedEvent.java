package com.example.moderationservice.application;

import org.springframework.modulith.events.Externalized;
import org.jmolecules.event.annotation.DomainEvent;

import java.util.UUID;

/**
 * External integration event indicating that moderation rejected a comment.
 *
 * <p>The reason is retained for comment status and API visibility. The event ID supports
 * durable deduplication while commentId identifies the aggregate to block.
 */
@Externalized("blog.events::comment.blocked")
@DomainEvent
public record CommentBlockedEvent(UUID eventId, UUID commentId, String reason) {
}
