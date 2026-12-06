/**
 * AMQP adapters for comment integration events and moderation replies.
 *
 * <p>The RabbitMQ topic exchange routes CommentPostedEvent and CommentPublishedEvent
 * externally and consumes validated/blocked reply routing keys.
 */
package com.example.commentservice.infrastructure.messaging.amqp;
