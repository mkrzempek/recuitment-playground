package com.example.moderationservice.application;

import com.example.moderationservice.domain.ModerationResult;
import com.example.moderationservice.domain.CommentModerationPolicy;
import com.example.moderationservice.domain.CommentText;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
/**
 * Application use case for moderating a posted comment and emitting a reply.
 */
public class CommentModerationService {
    private final CommentModerationPolicy moderationPolicy;
    private final ModerationReplyPort moderationReplyPort;

    public CommentModerationService(CommentModerationPolicy moderationPolicy,
                                    ModerationReplyPort moderationReplyPort) {
        this.moderationPolicy = moderationPolicy;
        this.moderationReplyPort = moderationReplyPort;
    }

    public void moderate(ModerateCommentCommand command) {
        ModerationResult result = moderationPolicy.evaluate(
                new CommentText(command.content()));
        UUID replyEventId = deriveReplyEventId(command.postedEventId(), command.commentId(), result);
        if (result.blocked()) {
            moderationReplyPort.publishBlocked(replyEventId, command.commentId(), result.reason());
            return;
        }
        moderationReplyPort.publishValidated(replyEventId, command.commentId());
    }

    private UUID deriveReplyEventId(UUID postedEventId, UUID commentId, ModerationResult result) {
        UUID sourceEventId = postedEventId == null ? commentId : postedEventId;
        String outcome = result.blocked() ? "blocked" : "validated";
        return UUID.nameUUIDFromBytes(
                (sourceEventId + ":" + outcome).getBytes(StandardCharsets.UTF_8));
    }
}
