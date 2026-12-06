package com.example.commentservice.application;

import org.springframework.modulith.events.Externalized;
import org.jmolecules.event.annotation.DomainEvent;

import java.util.UUID;

/**
 * Integration event emitted after a comment is accepted as pending moderation.
 *
 * Representing integration intent as a value object keeps contracts explicit and
 * separate from persistence models. The event is externalized to AMQP so moderation-service
 * can evaluate it without sharing comment-service persistence or domain classes.
 */
@Externalized("blog.events::comment.posted")
@DomainEvent
public record CommentPostedEvent(UUID eventId, UUID commentId, String postId, String author, String content) {
}
