@org.springframework.modulith.ApplicationModule(
        id = "moderation.domain",
        displayName = "Moderation domain",
        allowedDependencies = {}
)
/**
 * Domain model for moderation policy and outcomes.
 *
 * <p>CommentText, CommentModerationPolicy and ModerationResult capture business meaning without
 * persistence or messaging dependencies.
 */
package com.example.moderationservice.domain;
