@org.springframework.modulith.ApplicationModule(
        id = "comments.api",
        displayName = "Comment REST API",
        allowedDependencies = {"comments.application"}
)
/**
 * API adapters for the comment bounded context.
 *
 * <p>These classes expose REST endpoints and convert HTTP payloads into application commands.
 * Keeping adapters here protects domain and application layers from web framework coupling.
 */
package com.example.commentservice.api;
