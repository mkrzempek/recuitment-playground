@org.springframework.modulith.ApplicationModule(
        id = "moderation.application",
        displayName = "Moderation application",
        allowedDependencies = {"moderation.domain"}
)
/**
 * Application logic for moderation use cases.
 *
 * <p>The application service converts an incoming moderation command into a domain policy
 * evaluation and publishes the resulting decision through an outbound application port.
 */
package com.example.moderationservice.application;
