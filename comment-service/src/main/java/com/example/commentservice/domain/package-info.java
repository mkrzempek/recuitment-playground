@org.springframework.modulith.ApplicationModule(
        id = "comments.domain",
        displayName = "Comment domain",
        allowedDependencies = {}
)
/**
 * Domain model for the comment bounded context.
 *
 * <p>Aggregates, value types and repository abstractions live here because they express
 * core business language independent from frameworks and transport protocols.
 */
package com.example.commentservice.domain;
