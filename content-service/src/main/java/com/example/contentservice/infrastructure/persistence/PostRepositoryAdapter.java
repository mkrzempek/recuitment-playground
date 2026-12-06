package com.example.contentservice.infrastructure.persistence;

import com.example.contentservice.domain.Post;
import com.example.contentservice.domain.PostRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.example.contentservice.domain.PostEvent;
import com.example.contentservice.domain.PostEventType;

import java.util.List;
import java.util.Optional;

@Repository
class PostRepositoryAdapter implements PostRepository {
    private final SpringDataPostJpaRepository repository;
    private final SpringDataPostEventJpaRepository eventRepository;

    PostRepositoryAdapter(SpringDataPostJpaRepository repository,
                          SpringDataPostEventJpaRepository eventRepository) {
        this.repository = repository;
        this.eventRepository = eventRepository;
    }

    @Override
    public List<Post> findAll() {
        return repository.findAll().stream()
                .map(PostRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public Optional<Post> findById(Long id) {
        Optional<PostJpaEntity> projection = repository.findById(id);
        if (projection.isEmpty()) {
            return Optional.empty();
        }
        List<PostEvent> history = findHistory(id);
        Post fallback = toDomain(projection.get());
        if (history.stream().anyMatch(event -> event.type() == PostEventType.DELETED)) {
            return Optional.empty();
        }
        return Optional.of(Post.rehydrateFromEvents(id, history, fallback));
    }

    @Override
    @Transactional
    public Post save(Post post) {
        PostJpaEntity saved = repository.save(toEntity(post));
        post.assignId(saved.getId());
        for (PostEvent event : post.getUncommittedEvents()) {
            eventRepository.save(toEventEntity(event, saved.getId()));
        }
        post.clearUncommittedEvents();
        return toDomain(saved);
    }

    @Override
    @Transactional
    public void delete(Post post) {
        post.markDeleted();
        for (PostEvent event : post.getUncommittedEvents()) {
            eventRepository.save(toEventEntity(event, post.getId()));
        }
        repository.delete(toEntity(post));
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

    private static Post toDomain(PostJpaEntity entity) {
        return Post.rehydrate(
                entity.getId(),
                entity.getTitle(),
                entity.getBody(),
                entity.getAuthor(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private static PostJpaEntity toEntity(Post post) {
        return new PostJpaEntity(
                post.getId(),
                post.getTitle(),
                post.getBody(),
                post.getAuthor(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }

    private static PostEventJpaEntity toEventEntity(PostEvent event, Long postId) {
        return new PostEventJpaEntity(
                event.eventId(), postId, event.version(), event.type(),
                event.title(), event.body(), event.author(),
                event.previousTitle(), event.previousBody(), event.previousAuthor(),
                event.occurredAt());
    }
}
