@org.springframework.modulith.ApplicationModule(
        id = "moderation.infrastructure",
        displayName = "Moderation infrastructure",
        allowedDependencies = {"application", "domain"}
)
/**
 * Outer adapters and broker integration for moderation context.
 */
package com.example.moderationservice.infrastructure;
