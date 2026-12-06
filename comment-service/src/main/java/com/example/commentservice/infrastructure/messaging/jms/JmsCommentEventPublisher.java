package com.example.commentservice.infrastructure.messaging.jms;

import com.example.commentservice.application.CommentPostedEvent;
import com.example.commentservice.application.CommentPublishedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "jms")
public class JmsCommentEventPublisher {
    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;

    public JmsCommentEventPublisher(JmsTemplate jmsTemplate, ObjectMapper objectMapper) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
    }

    @ApplicationModuleListener
    public void onCommentPosted(CommentPostedEvent event) {
        jmsTemplate.convertAndSend("comment.posted", toJson(event));
    }

    @ApplicationModuleListener
    public void onCommentPublished(CommentPublishedEvent event) {
        jmsTemplate.convertAndSend("comment.published", toJson(event));
    }

    private String toJson(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize comment event", exception);
        }
    }
}
