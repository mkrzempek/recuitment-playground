package com.example.moderationservice.application;

import org.springframework.modulith.events.Externalized;

import java.util.UUID;

@Externalized("blog.events::comment.validated")
public record CommentValidatedEvent(UUID eventId, UUID commentId) {
}
