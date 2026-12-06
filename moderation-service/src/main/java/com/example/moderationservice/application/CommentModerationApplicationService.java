package com.example.moderationservice.application;

import com.example.moderationservice.domain.ModerationResult;
import org.springframework.stereotype.Service;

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
        if (result.blocked()) {
            moderationReplyPort.publishBlocked(command.commentId(), result.reason());
            return;
        }
        moderationReplyPort.publishValidated(command.commentId());
    }
}
