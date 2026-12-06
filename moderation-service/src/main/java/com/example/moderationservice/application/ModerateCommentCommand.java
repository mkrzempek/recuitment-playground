package com.example.moderationservice.application;

import java.util.UUID;

/**
 * Application command representing a comment that requires moderation.
 *
 * <p>The command carries correlation identifiers from the incoming integration event so
 * reply event IDs remain stable and deduplication can be performed downstream.
 */
public record ModerateCommentCommand(UUID postedEventId, UUID commentId,
                                     String postId, String author, String content) {
}
