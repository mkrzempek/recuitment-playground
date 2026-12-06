package com.example.moderationservice.application;

import java.util.UUID;

public interface ModerationReplyPort {
    void publishValidated(UUID eventId, UUID commentId);

    void publishBlocked(UUID eventId, UUID commentId, String reason);
}
