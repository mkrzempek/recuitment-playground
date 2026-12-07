package com.example.contentservice.infrastructure.persistence;

import com.example.contentservice.domain.Post;
import com.example.contentservice.domain.PostEvent;
import com.example.contentservice.domain.PostEventType;
import com.example.contentservice.domain.PostRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@org.jmolecules.ddd.annotation.Repository
class PostRepositoryAdapter implements PostRepository {
    private final SpringDataPostEventJpaRepository eventRepository;
    private final JdbcTemplate jdbcTemplate;

    PostRepositoryAdapter(SpringDataPostEventJpaRepository eventRepository,
                          JdbcTemplate jdbcTemplate) {
        this.eventRepository = eventRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Post> findAll() {
        return eventRepository.findDistinctPostIds().stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public Optional<Post> findById(Long id) {
        List<PostEvent> history = findHistory(id);
        if (history.isEmpty()) {
            return Optional.empty();
        }
        Post post = Post.rehydrateFromEvents(id, history);
        return post.isDeleted() ? Optional.empty() : Optional.of(post);
    }

    @Override
    @Transactional
    public Post save(Post post) {
        if (post.getId() == null) {
            Long postId = jdbcTemplate.queryForObject(
                    "select nextval('post_id_seq')", Long.class);
            post.assignId(postId);
        }
        for (PostEvent event : post.getUncommittedEvents()) {
            eventRepository.save(toEventEntity(event));
        }
        post.clearUncommittedEvents();
        return findById(post.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Post could not be rehydrated after save: " + post.getId()));
    }

    @Override
    @Transactional
    public void delete(Post post) {
        post.markDeleted();
        for (PostEvent event : post.getUncommittedEvents()) {
            eventRepository.save(toEventEntity(event));
        }
        post.clearUncommittedEvents();
    }

    @Override
    public List<PostEvent> findHistory(Long postId) {
        return eventRepository.findByPostIdOrderByVersionAsc(postId).stream()
                .map(entity -> PostEvent.rehydrate(
                        entity.getEventId(),
                        entity.getPostId(),
                        entity.getVersion(),
                        entity.getType(),
                        entity.getTitle(),
                        entity.getBody(),
                        entity.getAuthor(),
                        entity.getPreviousTitle(),
                        entity.getPreviousBody(),
                        entity.getPreviousAuthor(),
                        entity.getOccurredAt()))
                .toList();
    }

    private PostEventJpaEntity toEventEntity(PostEvent event) {
        return new PostEventJpaEntity(
                event.eventId(), event.postId(), event.version(), event.type(),
                event.title(), event.body(), event.author(),
                event.previousTitle(), event.previousBody(), event.previousAuthor(),
                event.occurredAt());
    }
}
