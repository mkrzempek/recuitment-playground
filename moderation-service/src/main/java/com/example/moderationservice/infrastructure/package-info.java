@org.springframework.modulith.ApplicationModule(
        id = "moderation.infrastructure",
        displayName = "Moderation infrastructure",
        allowedDependencies = {"moderation.application", "moderation.domain"}
)
/**
 * Outer adapters and broker integration for moderation context.
 */
package com.example.moderationservice.infrastructure;
