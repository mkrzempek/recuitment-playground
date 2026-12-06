package com.example.moderationservice.infrastructure.messaging;

import java.util.UUID;

public record CommentBlockedEvent(UUID commentId, String reason) {
}
