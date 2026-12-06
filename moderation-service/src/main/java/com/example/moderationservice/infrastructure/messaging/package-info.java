/**
 * RabbitMQ adapters for inbound and outbound moderation events.
 *
 * <p>Inbound listeners translate comment-posted payloads into application commands. Outbound
 * externalized reply events are routed back to comment-service. Broker interaction remains isolated
 * so policy can be tested independently from queue configuration and serialization details.
 */
package com.example.moderationservice.infrastructure.messaging;
