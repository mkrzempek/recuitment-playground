@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"application"}
)
/**
 * API adapters for the comment bounded context.
 *
 * <p>These classes expose REST endpoints and convert HTTP payloads into application commands.
 * Keeping adapters here protects domain and application layers from web framework coupling.
 */
package com.example.commentservice.api;
