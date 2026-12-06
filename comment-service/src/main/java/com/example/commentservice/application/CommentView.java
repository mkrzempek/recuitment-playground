package com.example.commentservice.application;

import com.example.commentservice.domain.Comment;
import com.example.commentservice.domain.CommentStatus;

import java.time.Instant;
import java.util.UUID;

public record CommentView(UUID id, String postId, String author, String authorName, String content,
                          String text, CommentStatus status, String moderationReason,
                          Instant createdAt, Instant updatedAt) {
    static CommentView from(Comment comment) {
        return new CommentView(
                comment.getId(),
                comment.getPostId(),
                comment.getAuthor(),
                comment.getAuthor(),
                comment.getContent(),
                comment.getContent(),
                comment.getStatus(),
                comment.getModerationReason(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
