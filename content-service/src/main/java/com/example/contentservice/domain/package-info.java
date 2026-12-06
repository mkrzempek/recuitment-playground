@org.springframework.modulith.ApplicationModule(
        id = "posts.domain",
        displayName = "Post domain",
        allowedDependencies = {}
)
/**
 * Domain objects for blog posts.
 *
 * <p>Even for CRUD-centric functionality, explicit aggregate and repository types document
 * where domain invariants and persistence boundaries belong in DDD.
 */
package com.example.contentservice.domain;
