package com.example.moderationservice.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CommentModerationPolicyTest {
    private final CommentModerationPolicy policy =
            new CommentModerationPolicy(List.of("spam", "offensive", "abuse", "scam"));

    @Test
    void blocksOffendingComment() {
        ModerationResult result = policy.evaluate(new CommentText("This post is spam"));

        assertThat(result.blocked()).isTrue();
        assertThat(result.reason()).contains("spam");
    }

    @Test
    void allowsCleanComment() {
        ModerationResult result =
                policy.evaluate(new CommentText("A thoughtful and friendly comment"));

        assertThat(result.blocked()).isFalse();
        assertThat(result.reason()).isNull();
    }

    @Test
    void blocksEmptyComment() {
        assertThat(policy.evaluate(new CommentText("   ")).blocked()).isTrue();
    }
}
