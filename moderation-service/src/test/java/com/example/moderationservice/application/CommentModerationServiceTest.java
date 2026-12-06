package com.example.moderationservice.application;

import com.example.moderationservice.domain.CommentModerationPolicy;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class CommentModerationServiceTest {
    private final CommentModerationPolicy moderationPolicy =
            new CommentModerationPolicy(List.of("spam", "offensive", "abuse", "scam"));
    private final ModerationReplyPort moderationReplyPort = mock(ModerationReplyPort.class);
    private final CommentModerationService applicationService =
            new CommentModerationService(moderationPolicy, moderationReplyPort);

    @Test
    void publishesBlockedReplyForOffendingContent() {
        UUID commentId = UUID.randomUUID();

        applicationService.moderate(new ModerateCommentCommand(
                UUID.randomUUID(), commentId, "post-1", "Ada", "This is spam"
        ));

        verify(moderationReplyPort).publishBlocked(
                org.mockito.ArgumentMatchers.any(UUID.class),
                org.mockito.ArgumentMatchers.eq(commentId),
                org.mockito.ArgumentMatchers.eq("Comment contains offending word: spam"));
        verifyNoMoreInteractions(moderationReplyPort);
    }

    @Test
    void publishesValidatedReplyForCleanContent() {
        UUID commentId = UUID.randomUUID();

        applicationService.moderate(new ModerateCommentCommand(
                UUID.randomUUID(), commentId, "post-1", "Ada", "This is a thoughtful comment"
        ));

        verify(moderationReplyPort).publishValidated(
                org.mockito.ArgumentMatchers.any(UUID.class),
                org.mockito.ArgumentMatchers.eq(commentId));
        verifyNoMoreInteractions(moderationReplyPort);
    }
}
