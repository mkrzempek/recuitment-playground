package com.example.moderationservice.application;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class CommentModerationApplicationServiceTest {
    private final ModerationService moderationService = new ModerationService("spam,offensive,abuse,scam");
    private final ModerationReplyPort moderationReplyPort = mock(ModerationReplyPort.class);
    private final CommentModerationApplicationService applicationService =
            new CommentModerationApplicationService(moderationService, moderationReplyPort);

    @Test
    void publishesBlockedReplyForOffendingContent() {
        UUID commentId = UUID.randomUUID();

        applicationService.moderate(new ModerateCommentCommand(
                commentId, "post-1", "Ada", "This is spam"
        ));

        verify(moderationReplyPort).publishBlocked(commentId, "Comment contains offending word: spam");
        verifyNoMoreInteractions(moderationReplyPort);
    }

    @Test
    void publishesValidatedReplyForCleanContent() {
        UUID commentId = UUID.randomUUID();

        applicationService.moderate(new ModerateCommentCommand(
                commentId, "post-1", "Ada", "This is a thoughtful comment"
        ));

        verify(moderationReplyPort).publishValidated(commentId);
        verifyNoMoreInteractions(moderationReplyPort);
    }
}
