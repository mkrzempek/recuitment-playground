@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"domain"}
)
/**
 * Application services for content use cases.
 *
 * <p>Application services model use-case orchestration and persistence coordination, keeping
 * controller code thin and aggregate code focused on state invariants.
 */
package com.example.contentservice.application;
