package com.example.moderationservice.infrastructure.messaging.amqp;

import com.example.moderationservice.application.ModerationReplyPort;
import com.example.moderationservice.infrastructure.messaging.CommentBlockedEvent;
import com.example.moderationservice.infrastructure.messaging.CommentValidatedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "amqp", matchIfMissing = true)
/**
 * RabbitMQ adapter implementing moderation reply publishing port.
 */
public class RabbitModerationReplyPublisher implements ModerationReplyPort {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public RabbitModerationReplyPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishValidated(UUID eventId, UUID commentId) {
        String payload = toJson(new CommentValidatedEvent(eventId, commentId));
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "comment.validated", payload);
    }

    @Override
    public void publishBlocked(UUID eventId, UUID commentId, String reason) {
        String payload = toJson(new CommentBlockedEvent(eventId, commentId, reason));
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "comment.blocked", payload);
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize moderation reply", exception);
        }
    }
}
