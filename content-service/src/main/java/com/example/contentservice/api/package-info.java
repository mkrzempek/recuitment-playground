@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"application"}
)
/**
 * REST adapters for post management.
 *
 * <p>Controllers and exception translators belong to API layer because they are transport
 * concerns, while business behavior remains in application/domain code.
 */
package com.example.contentservice.api;
