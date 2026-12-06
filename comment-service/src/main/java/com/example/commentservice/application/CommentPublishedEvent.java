package com.example.commentservice.application;

import java.util.UUID;

public record CommentPublishedEvent(UUID commentId, String postId, String author, String content) {
}
