package com.example.moderationservice.infrastructure.messaging.jms;

import com.example.moderationservice.application.CommentModerationApplicationService;
import com.example.moderationservice.application.ModerateCommentCommand;
import com.example.moderationservice.infrastructure.messaging.CommentPostedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.TextMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "jms")
/**
 * JMS inbound adapter for posted-comment events.
 */
public class JmsCommentModerationListener {
    private final CommentModerationApplicationService moderationApplicationService;
    private final ObjectMapper objectMapper;

    public JmsCommentModerationListener(
            CommentModerationApplicationService moderationApplicationService,
            ObjectMapper objectMapper) {
        this.moderationApplicationService = moderationApplicationService;
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = "comment.posted")
    public void onCommentPosted(TextMessage message) {
        try {
            CommentPostedEvent event = objectMapper.readValue(
                    message.getText(), CommentPostedEvent.class);
            moderationApplicationService.moderate(new ModerateCommentCommand(
                    event.eventId(),
                    event.commentId(),
                    event.postId(),
                    event.author(),
                    event.content()
            ));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not process CommentPosted JMS event", exception);
        }
    }
}
