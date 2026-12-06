package com.example.commentservice.infrastructure.messaging.jms;

import com.example.commentservice.application.CommentApplicationService;
import com.example.commentservice.application.ModerationDecision;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.TextMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.nio.charset.StandardCharsets;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "jms")
/**
 * JMS listener for moderation replies.
 */
public class JmsCommentReplyListener {
    private final CommentApplicationService commentApplicationService;
    private final ObjectMapper objectMapper;

    public JmsCommentReplyListener(CommentApplicationService commentApplicationService,
                                   ObjectMapper objectMapper) {
        this.commentApplicationService = commentApplicationService;
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = "comment.validated")
    public void receiveValidated(TextMessage message) {
        applyReply(message, false);
    }

    @JmsListener(destination = "comment.blocked")
    public void receiveBlocked(TextMessage message) {
        applyReply(message, true);
    }

    private void applyReply(TextMessage message, boolean blocked) {
        try {
            JsonNode json = objectMapper.readTree(message.getText());
            UUID commentId = UUID.fromString(json.get("commentId").asText());
            UUID eventId = json.has("eventId")
                    ? UUID.fromString(json.get("eventId").asText())
                    : UUID.nameUUIDFromBytes(
                            ((blocked ? "comment.blocked" : "comment.validated") + ":"
                                    + commentId).getBytes(StandardCharsets.UTF_8));
            String reason = blocked && json.has("reason") ? json.get("reason").asText() : null;
            commentApplicationService.applyModeration(
                    new ModerationDecision(eventId, commentId, reason, blocked));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not process moderation JMS reply", exception);
        }
    }
}
