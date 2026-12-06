package com.example.commentservice.domain;

import java.util.UUID;

public interface ModerationReplyRepository {
    boolean tryRecord(UUID eventId);
}
