/**
 * RabbitMQ adapters for moderation input and reply output.
 *
 * <p>CommentPostedEvent is consumed for policy evaluation. CommentValidatedEvent and
 * CommentBlockedEvent are externalized to the blog.events topic exchange.
 */
package com.example.moderationservice.infrastructure.messaging.amqp;
