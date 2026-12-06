@org.springframework.modulith.ApplicationModule(
        id = "comments.infrastructure",
        displayName = "Comment infrastructure",
        allowedDependencies = {"application", "domain"}
)
/**
 * Outer adapters and technology-specific implementations.
 */
package com.example.commentservice.infrastructure;
