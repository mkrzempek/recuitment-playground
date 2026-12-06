package com.example.moderationservice.application;

import java.util.UUID;

public interface ModerationReplyPort {
    void publishValidated(UUID commentId);

    void publishBlocked(UUID commentId, String reason);
}
