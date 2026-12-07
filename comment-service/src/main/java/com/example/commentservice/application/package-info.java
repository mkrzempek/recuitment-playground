@org.springframework.modulith.ApplicationModule(
        id = "comments.application",
        displayName = "Comment application",
        allowedDependencies = {"comments.domain"}
)
/**
 * Application-layer orchestration for comment use cases.
 *
 * <p>The application layer coordinates transactions and repository usage, then delegates
 * invariant checks to aggregates. This keeps workflow logic explicit and testable.
 */
package com.example.commentservice.application;
