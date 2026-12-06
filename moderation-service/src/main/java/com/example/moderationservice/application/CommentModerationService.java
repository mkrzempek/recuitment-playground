package com.example.moderationservice.application;

import com.example.moderationservice.domain.ModerationResult;
import com.example.moderationservice.domain.CommentModerationPolicy;
import com.example.moderationservice.domain.CommentText;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
/**
 * Application use case for moderating a posted comment and emitting a reply.
 *
 * <p>The use case converts command data into a domain CommentText, applies the moderation
 * policy, derives a deterministic reply event ID, and publishes one validated or blocked event.
 */
public class CommentModerationService {
    private final CommentModerationPolicy moderationPolicy;
    private final ApplicationEventPublisher eventPublisher;

    public CommentModerationService(CommentModerationPolicy moderationPolicy,
                                    ApplicationEventPublisher eventPublisher) {
        this.moderationPolicy = moderationPolicy;
        this.eventPublisher = eventPublisher;
    }

    public void moderate(ModerateCommentCommand command) {
        ModerationResult result = moderationPolicy.evaluate(
                new CommentText(command.content()));
        UUID replyEventId = deriveReplyEventId(command.postedEventId(), command.commentId(), result);
        if (result.blocked()) {
            eventPublisher.publishEvent(new CommentBlockedEvent(
                    replyEventId, command.commentId(), result.reason()));
            return;
        }
        eventPublisher.publishEvent(new CommentValidatedEvent(
                replyEventId, command.commentId()));
    }

    private UUID deriveReplyEventId(UUID postedEventId, UUID commentId, ModerationResult result) {
        UUID sourceEventId = postedEventId == null ? commentId : postedEventId;
        String outcome = result.blocked() ? "blocked" : "validated";
        return UUID.nameUUIDFromBytes(
                (sourceEventId + ":" + outcome).getBytes(StandardCharsets.UTF_8));
    }
}
