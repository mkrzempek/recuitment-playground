package com.example.commentservice.application;

import com.example.commentservice.domain.Comment;
import com.example.commentservice.domain.CommentRepository;
import com.example.commentservice.domain.ModerationReplyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.AssertablePublishedEvents;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ApplicationModuleTest
class CommentModerationEventTest {
    @MockitoBean
    private CommentRepository commentRepository;

    @MockitoBean
    private ModerationReplyRepository moderationReplyRepository;

    @Autowired
    private CommentApplicationService commentApplicationService;

    @Test
    void approvedModerationPublishesCommentPublishedEvent(
            AssertablePublishedEvents events) {
        UUID commentId = UUID.randomUUID();
        Comment comment = Comment.add(
                commentId, "post-1", "Ada", "A calm comment");

        when(moderationReplyRepository.tryRecord(any())).thenReturn(true);
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(comment));
        when(commentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        commentApplicationService.applyModeration(
                new ModerationDecision(UUID.randomUUID(), commentId, null, false));

        events.assertThat()
                .contains(CommentPublishedEvent.class)
                .matching(CommentPublishedEvent::commentId, commentId);
    }

    @Test
    void blockedModerationDoesNotPublishCommentPublishedEvent(
            AssertablePublishedEvents events) {
        UUID commentId = UUID.randomUUID();
        Comment comment = Comment.add(
                commentId, "post-1", "Ada", "This comment is spam");

        when(moderationReplyRepository.tryRecord(any())).thenReturn(true);
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(comment));
        when(commentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        boolean applied = commentApplicationService.applyModeration(
                new ModerationDecision(
                        UUID.randomUUID(),
                        commentId,
                        "Comment contains offending word: spam",
                        true));

        assertThat(applied).isTrue();
        assertThat(comment.getStatus()).isEqualTo(com.example.commentservice.domain.CommentStatus.BLOCKED);
        assertThat(events.eventOfTypeWasPublished(CommentPublishedEvent.class)).isFalse();
    }
}
