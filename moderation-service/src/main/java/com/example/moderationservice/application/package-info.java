@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"domain"}
)
/**
 * Application logic for moderation use cases.
 *
 * <p>The moderation service class encapsulates scoring policy, which is easier for newcomers to
 * evolve than embedding rules directly in message listener adapters.
 */
package com.example.moderationservice.application;
