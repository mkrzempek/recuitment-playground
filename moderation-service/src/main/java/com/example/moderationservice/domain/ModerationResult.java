package com.example.moderationservice.domain;

import java.util.Optional;

public record ModerationResult(boolean blocked, String reason) {
    public static ModerationResult allowed() {
        return new ModerationResult(false, null);
    }

    public static ModerationResult blocked(String reason) {
        return new ModerationResult(true, reason);
    }
}
