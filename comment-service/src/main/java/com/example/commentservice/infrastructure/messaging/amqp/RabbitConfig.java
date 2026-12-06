package com.example.commentservice.infrastructure.messaging.amqp;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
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
