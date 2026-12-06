package com.example.commentservice.infrastructure.messaging;

import java.util.UUID;

public record CommentValidatedEvent(UUID commentId) {
}
