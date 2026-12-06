package com.example.commentservice.infrastructure.messaging.amqp;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "messaging.transport", havingValue = "amqp", matchIfMissing = true)
/**
 * RabbitMQ topology definition for comment-service adapters.
 *
 * Messaging configuration is infrastructure detail and belongs to the outer onion
 * layer, not to application/domain code.
 */
public class RabbitConfig {
    public static final String EXCHANGE = "blog.events";
    public static final String REPLY_QUEUE = "comment.moderation-replies";

    @Bean
    public TopicExchange blogEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue commentModerationRepliesQueue() {
        return new Queue(REPLY_QUEUE, true);
    }

    @Bean
    public Binding validatedBinding(Queue commentModerationRepliesQueue,
                                    TopicExchange blogEventsExchange) {
        return BindingBuilder.bind(commentModerationRepliesQueue)
                .to(blogEventsExchange).with("comment.validated");
    }

    @Bean
    public Binding blockedBinding(Queue commentModerationRepliesQueue,
                                  TopicExchange blogEventsExchange) {
        return BindingBuilder.bind(commentModerationRepliesQueue)
                .to(blogEventsExchange).with("comment.blocked");
    }
}
