package com.example.moderationservice.infrastructure.messaging;

import java.util.UUID;

public record CommentPostedEvent(UUID commentId, String postId, String author, String content) {
}
