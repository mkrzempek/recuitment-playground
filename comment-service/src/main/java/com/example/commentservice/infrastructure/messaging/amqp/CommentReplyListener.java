package com.example.commentservice.infrastructure.messaging.amqp;

import com.example.commentservice.application.CommentApplicationService;
import com.example.commentservice.application.ModerationDecision;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.nio.charset.StandardCharsets;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "amqp", matchIfMissing = true)
/**
 * Infrastructure listener consuming moderation replies from RabbitMQ.
 *
 * As an adapter it converts messaging payloads into application decisions and
 * delegates invariant enforcement to the aggregate workflow.
 */
public class CommentReplyListener {
    private final CommentApplicationService commentApplicationService;
    private final ObjectMapper objectMapper;

    public CommentReplyListener(CommentApplicationService commentApplicationService,
                                ObjectMapper objectMapper) {
        this.commentApplicationService = commentApplicationService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.REPLY_QUEUE)
    public void receiveReply(@Payload String payload,
                             @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        try {
            JsonNode json = objectMapper.readTree(payload);
            UUID commentId = UUID.fromString(json.get("commentId").asText());
            UUID eventId = json.has("eventId")
                    ? UUID.fromString(json.get("eventId").asText())
                    : UUID.nameUUIDFromBytes(
                            (routingKey + ":" + commentId).getBytes(StandardCharsets.UTF_8));
            if ("comment.validated".equals(routingKey)) {
                commentApplicationService.applyModeration(
                        new ModerationDecision(eventId, commentId, null, false));
            } else if ("comment.blocked".equals(routingKey)) {
                String reason = json.has("reason") ? json.get("reason").asText() : null;
                commentApplicationService.applyModeration(
                        new ModerationDecision(eventId, commentId, reason, true));
            }
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not process moderation reply event", exception);
        }
    }
}
