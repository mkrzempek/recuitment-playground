package com.example.moderationservice.application;

import com.example.moderationservice.domain.ModerationResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ModerationServiceTest {
    private final ModerationService service =
            new ModerationService("spam,offensive,abuse,scam");

    @Test
    void blocksOffendingComment() {
        ModerationResult result = service.validate("This post is spam");

        assertThat(result.blocked()).isTrue();
        assertThat(result.reason()).contains("spam");
    }

    @Test
    void allowsCleanComment() {
        ModerationResult result = service.validate("A thoughtful and friendly comment");

        assertThat(result.blocked()).isFalse();
        assertThat(result.reason()).isNull();
    }

    @Test
    void blocksEmptyComment() {
        assertThat(service.validate("   ").blocked()).isTrue();
    }
}
