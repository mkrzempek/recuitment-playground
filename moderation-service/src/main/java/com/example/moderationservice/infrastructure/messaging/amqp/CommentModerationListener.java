package com.example.moderationservice.infrastructure.messaging.amqp;

import com.example.moderationservice.application.CommentModerationApplicationService;
import com.example.moderationservice.application.ModerateCommentCommand;
import com.example.moderationservice.infrastructure.messaging.CommentPostedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "amqp", matchIfMissing = true)
/**
 * RabbitMQ adapter that reacts to CommentPosted integration events.
 *
 * Listeners belong to infrastructure because they translate external messages into
 * application calls and publish integration replies.
 */
public class CommentModerationListener {
    private final CommentModerationApplicationService moderationApplicationService;
    private final ObjectMapper objectMapper;

    public CommentModerationListener(CommentModerationApplicationService moderationApplicationService,
                                     ObjectMapper objectMapper) {
        this.moderationApplicationService = moderationApplicationService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.COMMENT_POSTED_QUEUE)
    public void onCommentPosted(String payload) {
        try {
            CommentPostedEvent event = objectMapper.readValue(payload, CommentPostedEvent.class);
            moderationApplicationService.moderate(new ModerateCommentCommand(
                    event.eventId(),
                    event.commentId(),
                    event.postId(),
                    event.author(),
                    event.content()
            ));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not process CommentPosted event", exception);
        }
    }
}
