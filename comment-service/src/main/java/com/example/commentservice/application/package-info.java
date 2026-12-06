@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"domain"}
)
/**
 * Application-layer orchestration for comment use cases.
 *
 * <p>The application layer coordinates transactions and repository usage, then delegates
 * invariant checks to aggregates. This keeps workflow logic explicit and testable.
 */
package com.example.commentservice.application;
