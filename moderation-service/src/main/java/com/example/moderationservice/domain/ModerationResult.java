package com.example.moderationservice.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * Value object describing moderation outcome and reason.
 *
 * Value objects communicate business meaning without identity and keep policy
 * results explicit at service boundaries.
 */
@ValueObject
public record ModerationResult(boolean blocked, String reason) {
    public static ModerationResult allowed() {
        return new ModerationResult(false, null);
    }

    public static ModerationResult blocked(String reason) {
        return new ModerationResult(true, reason);
    }
}
