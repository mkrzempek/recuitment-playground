package com.example.commentservice.infrastructure.messaging;

import java.util.UUID;

public record CommentBlockedEvent(UUID commentId, String reason) {
}
