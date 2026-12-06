package com.example.moderationservice.application;

import org.springframework.modulith.events.Externalized;
import org.jmolecules.event.annotation.DomainEvent;

import java.util.UUID;

/**
 * External integration event indicating that moderation approved a comment.
 *
 * <p>The comment service uses eventId for deduplication and commentId to apply the
 * PUBLISHED transition to the correct comment aggregate.
 */
@Externalized("blog.events::comment.validated")
@DomainEvent
public record CommentValidatedEvent(UUID eventId, UUID commentId) {
}
