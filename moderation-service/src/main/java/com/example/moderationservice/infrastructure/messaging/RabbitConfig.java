package com.example.moderationservice.infrastructure.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "blog.events";
    public static final String COMMENT_POSTED_QUEUE = "comment.posted";

    @Bean
    public TopicExchange blogEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue commentPostedQueue() {
        return new Queue(COMMENT_POSTED_QUEUE, true);
    }

    @Bean
    public Binding commentPostedBinding(Queue commentPostedQueue,
                                        TopicExchange blogEventsExchange) {
        return BindingBuilder.bind(commentPostedQueue)
                .to(blogEventsExchange).with("comment.posted");
    }
}
