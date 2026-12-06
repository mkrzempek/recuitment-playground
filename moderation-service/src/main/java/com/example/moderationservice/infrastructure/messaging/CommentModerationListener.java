package com.example.moderationservice.infrastructure.messaging;

import com.example.moderationservice.application.ModerationService;
import com.example.moderationservice.domain.ModerationResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
/**
 * RabbitMQ adapter that reacts to CommentPosted integration events.
 *
 * Listeners belong to infrastructure because they translate external messages into
 * application calls and publish integration replies.
 */
public class CommentModerationListener {
    private final ModerationService moderationService;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public CommentModerationListener(ModerationService moderationService,
                                     RabbitTemplate rabbitTemplate,
                                     ObjectMapper objectMapper) {
        this.moderationService = moderationService;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.COMMENT_POSTED_QUEUE)
    public void onCommentPosted(String payload) {
        try {
            CommentPostedEvent event = objectMapper.readValue(payload, CommentPostedEvent.class);
            ModerationResult result = moderationService.validate(event.content());

            if (result.blocked()) {
                String reply = objectMapper.writeValueAsString(
                        new CommentBlockedEvent(event.commentId(), result.reason()));
                rabbitTemplate.convertAndSend(
                        RabbitConfig.EXCHANGE, "comment.blocked", reply);
            } else {
                String reply = objectMapper.writeValueAsString(
                        new CommentValidatedEvent(event.commentId()));
                rabbitTemplate.convertAndSend(
                        RabbitConfig.EXCHANGE, "comment.validated", reply);
            }
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not process CommentPosted event", exception);
        }
    }
}
