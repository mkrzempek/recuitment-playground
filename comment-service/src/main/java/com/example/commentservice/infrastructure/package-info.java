@org.springframework.modulith.ApplicationModule(
        id = "comments.infrastructure",
        displayName = "Comment infrastructure",
        allowedDependencies = {"comments.application", "comments.domain"}
)
/**
 * Outer adapters and technology-specific implementations.
 */
package com.example.commentservice.infrastructure;
