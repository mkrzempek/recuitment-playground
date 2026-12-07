@org.springframework.modulith.ApplicationModule(
        id = "posts.infrastructure",
        displayName = "Post infrastructure",
        allowedDependencies = {"posts.application", "posts.domain"}
)
/**
 * Outer technology adapters for content context.
 */
package com.example.contentservice.infrastructure;
