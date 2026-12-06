package com.example.commentservice.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CommentTest {
    @Test
    void pendingCommentOnlyPublishesOnce() {
        Comment comment = Comment.add(UUID.randomUUID(), "1", "Ada", "Hello");

        assertThat(comment.publish()).isTrue();
        assertThat(comment.getStatus()).isEqualTo(CommentStatus.PUBLISHED);
        assertThat(comment.publish()).isFalse();
    }

    @Test
    void blockedCommentDoesNotPublish() {
        Comment comment = Comment.add(UUID.randomUUID(), "1", "Ada", "spam");

        assertThat(comment.block("offending word")).isTrue();
        assertThat(comment.getStatus()).isEqualTo(CommentStatus.BLOCKED);
        assertThat(comment.publish()).isFalse();
    }
}
