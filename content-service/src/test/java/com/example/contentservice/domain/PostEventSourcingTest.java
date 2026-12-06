package com.example.contentservice.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PostEventSourcingTest {
    @Test
    void editCreatesAuditEventWithoutMutatingCreatedEvent() {
        Post post = Post.createNew("Original", "Body", "Ada");
        List<PostEvent> created = post.getUncommittedEvents();

        assertThat(post.update("Edited", "New body", "Ada")).isTrue();
        assertThat(post.getTitle()).isEqualTo("Edited");
        assertThat(post.getVersion()).isEqualTo(2);

        List<PostEvent> changes = post.getUncommittedEvents();
        assertThat(created).hasSize(1);
        assertThat(changes).extracting(PostEvent::type)
                .containsExactly(PostEventType.CREATED, PostEventType.UPDATED);
        assertThat(changes.get(1).previousTitle()).isEqualTo("Original");
        assertThat(changes.get(1).previousBody()).isEqualTo("Body");
    }

    @Test
    void unchangedEditDoesNotCreateAuditEvent() {
        Post post = Post.createNew("Title", "Body", "Ada");

        assertThat(post.update("Title", "Body", "Ada")).isFalse();
        assertThat(post.getUncommittedEvents()).hasSize(1);
    }
}
