package com.example.moderationservice.infrastructure.messaging;

import java.util.UUID;

public record CommentValidatedEvent(UUID commentId) {
}
