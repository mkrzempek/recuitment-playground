package com.example.moderationservice.application;

import java.util.UUID;

public record ModerateCommentCommand(UUID postedEventId, UUID commentId,
                                     String postId, String author, String content) {
}
