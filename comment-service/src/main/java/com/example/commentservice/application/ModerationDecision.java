package com.example.commentservice.application;

import java.util.UUID;

public record ModerationDecision(UUID commentId, String reason, boolean blocked) {
}
