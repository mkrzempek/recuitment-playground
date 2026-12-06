package com.example.moderationservice.application;

import com.example.moderationservice.domain.CommentModerationPolicy;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CommentModerationServiceTest {
    private final CommentModerationPolicy moderationPolicy =
            new CommentModerationPolicy(List.of("spam", "offensive", "abuse", "scam"));
    private final ApplicationEventPublisher eventPublisher =
            mock(ApplicationEventPublisher.class);
    private final CommentModerationService applicationService =
            new CommentModerationService(moderationPolicy, eventPublisher);

    @Test
    void publishesBlockedReplyForOffendingContent() {
        UUID commentId = UUID.randomUUID();

        applicationService.moderate(new ModerateCommentCommand(
                UUID.randomUUID(), commentId, "post-1", "Ada", "This is spam"
        ));

        org.mockito.ArgumentCaptor<Object> event =
                org.mockito.ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertThat(event.getValue()).isInstanceOf(CommentBlockedEvent.class);
        CommentBlockedEvent blocked = (CommentBlockedEvent) event.getValue();
        assertThat(blocked.commentId()).isEqualTo(commentId);
        assertThat(blocked.reason()).isEqualTo("Comment contains offending word: spam");
    }

    @Test
    void publishesValidatedReplyForCleanContent() {
        UUID commentId = UUID.randomUUID();

        applicationService.moderate(new ModerateCommentCommand(
                UUID.randomUUID(), commentId, "post-1", "Ada", "This is a thoughtful comment"
        ));

        org.mockito.ArgumentCaptor<Object> event =
                org.mockito.ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertThat(event.getValue()).isInstanceOf(CommentValidatedEvent.class);
        CommentValidatedEvent validated = (CommentValidatedEvent) event.getValue();
        assertThat(validated.commentId()).isEqualTo(commentId);
    }
}
