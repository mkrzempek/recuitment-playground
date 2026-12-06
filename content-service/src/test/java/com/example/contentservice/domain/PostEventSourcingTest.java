package com.example.contentservice.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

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

    @Test
    void restoresStateAndDeletedStatusFromEventStream() {
        Instant now = Instant.now();
        UUID createdId = UUID.randomUUID();
        UUID updatedId = UUID.randomUUID();
        UUID deletedId = UUID.randomUUID();
        List<PostEvent> events = List.of(
                PostEvent.rehydrate(createdId, 42L, 1, PostEventType.CREATED,
                        "Original", "Body", "Ada", null, null, null, now),
                PostEvent.rehydrate(updatedId, 42L, 2, PostEventType.UPDATED,
                        "Edited", "New body", "Ada", "Original", "Body", "Ada", now.plusSeconds(1)),
                PostEvent.rehydrate(deletedId, 42L, 3, PostEventType.DELETED,
                        "Edited", "New body", "Ada", null, null, null, now.plusSeconds(2))
        );

        Post post = Post.rehydrateFromEvents(42L, events);

        assertThat(post.getTitle()).isEqualTo("Edited");
        assertThat(post.getVersion()).isEqualTo(3);
        assertThat(post.isDeleted()).isTrue();
    }
}
