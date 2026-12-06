/**
 * RabbitMQ adapters for inbound and outbound moderation events.
 *
 * <p>By isolating broker interaction in infrastructure, the moderation policy can be tested
 * independently from queue configuration and serialization details.
 */
package com.example.moderationservice.infrastructure.messaging;
