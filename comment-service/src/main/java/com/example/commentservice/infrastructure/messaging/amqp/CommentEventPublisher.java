package com.example.commentservice.infrastructure.messaging.amqp;

import com.example.commentservice.application.CommentPostedEvent;
import com.example.commentservice.application.CommentPublishedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "amqp", matchIfMissing = true)
public class CommentEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public CommentEventPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @ApplicationModuleListener
    public void onCommentPosted(CommentPostedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE, "comment.posted", toJson(event));
    }

    @ApplicationModuleListener
    public void onCommentPublished(CommentPublishedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE, "comment.published", toJson(event));
    }

    private String toJson(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize comment event", exception);
        }
    }
}
