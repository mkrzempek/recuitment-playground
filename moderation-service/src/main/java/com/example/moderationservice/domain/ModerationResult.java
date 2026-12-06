package com.example.moderationservice.domain;

import java.util.Optional;

/**
 * Value object describing moderation outcome and reason.
 *
 * Value objects communicate business meaning without identity and keep policy
 * results explicit at service boundaries.
 */
public record ModerationResult(boolean blocked, String reason) {
    public static ModerationResult allowed() {
        return new ModerationResult(false, null);
    }

    public static ModerationResult blocked(String reason) {
        return new ModerationResult(true, reason);
    }
}
