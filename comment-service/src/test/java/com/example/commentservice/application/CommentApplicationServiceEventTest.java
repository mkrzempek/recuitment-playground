package com.example.commentservice.application;

import com.example.commentservice.domain.CommentRepository;
import com.example.commentservice.domain.ModerationReplyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.AssertablePublishedEvents;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ApplicationModuleTest
class CommentApplicationServiceEventTest {
    @MockitoBean
    private CommentRepository commentRepository;

    @MockitoBean
    private ModerationReplyRepository moderationReplyRepository;

    @Autowired
    private CommentApplicationService commentApplicationService;

    @Test
    void createPublishesCommentPostedEvent(AssertablePublishedEvents events) {
        when(commentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        CommentView created = commentApplicationService.createComment(
                new CreateCommentCommand("post-1", "Ada", "A calm comment"));

        assertThat(created.status().name()).isEqualTo("PENDING");
        events.assertThat()
                .contains(CommentPostedEvent.class)
                .matching(CommentPostedEvent::postId, "post-1");
    }
}
