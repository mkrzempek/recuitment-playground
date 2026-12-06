package com.example.moderationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
/**
 * Bootstraps the moderation bounded context.
 *
 * As composition root it wires adapters and services while core moderation rules
 * remain in application/domain types.
 */
public class ModerationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ModerationServiceApplication.class, args);
    }
}
