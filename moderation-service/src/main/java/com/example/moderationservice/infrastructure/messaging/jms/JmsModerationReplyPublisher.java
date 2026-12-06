package com.example.moderationservice.infrastructure.messaging.jms;

import com.example.moderationservice.application.ModerationReplyPort;
import com.example.moderationservice.infrastructure.messaging.CommentBlockedEvent;
import com.example.moderationservice.infrastructure.messaging.CommentValidatedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "jms")
/**
 * JMS outbound adapter implementing moderation reply publishing.
 */
public class JmsModerationReplyPublisher implements ModerationReplyPort {
    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;

    public JmsModerationReplyPublisher(JmsTemplate jmsTemplate, ObjectMapper objectMapper) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishValidated(UUID eventId, UUID commentId) {
        jmsTemplate.convertAndSend("comment.validated",
                toJson(new CommentValidatedEvent(eventId, commentId)));
    }

    @Override
    public void publishBlocked(UUID eventId, UUID commentId, String reason) {
        jmsTemplate.convertAndSend("comment.blocked",
                toJson(new CommentBlockedEvent(eventId, commentId, reason)));
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize moderation reply", exception);
        }
    }
}
