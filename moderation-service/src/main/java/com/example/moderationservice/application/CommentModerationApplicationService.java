package com.example.moderationservice.application;

import com.example.moderationservice.domain.ModerationResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
/**
 * Application use case for moderating a posted comment and emitting a reply.
 */
public class CommentModerationApplicationService {
    private final ModerationService moderationService;
    private final ModerationReplyPort moderationReplyPort;

    public CommentModerationApplicationService(ModerationService moderationService,
                                               ModerationReplyPort moderationReplyPort) {
        this.moderationService = moderationService;
        this.moderationReplyPort = moderationReplyPort;
    }

    public void moderate(ModerateCommentCommand command) {
        ModerationResult result = moderationService.validate(command.content());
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
