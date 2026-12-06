package com.example.moderationservice.application;

import org.springframework.modulith.events.Externalized;

import java.util.UUID;

@Externalized("blog.events::comment.blocked")
public record CommentBlockedEvent(UUID eventId, UUID commentId, String reason) {
}
