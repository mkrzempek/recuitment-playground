package com.example.commentservice.infrastructure.persistence;

import com.example.commentservice.domain.OutboxEvent;
import com.example.commentservice.domain.OutboxRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class OutboxRepositoryAdapter implements OutboxRepository {
    private final SpringDataOutboxJpaRepository repository;

    OutboxRepositoryAdapter(SpringDataOutboxJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public OutboxEvent save(OutboxEvent event) {
        return toDomain(repository.save(toEntity(event)));
    }

    @Override
    public Optional<OutboxEvent> findById(UUID id) {
        return repository.findById(id).map(OutboxRepositoryAdapter::toDomain);
    }

    @Override
    public List<OutboxEvent> findTop50ByPublishedAtIsNullOrderByCreatedAtAsc() {
        return repository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc().stream()
                .map(OutboxRepositoryAdapter::toDomain)
                .toList();
    }

    private static OutboxEvent toDomain(OutboxEventJpaEntity entity) {
        return OutboxEvent.rehydrate(
                entity.getId(),
                entity.getAggregateId(),
                entity.getEventType(),
                entity.getPayload(),
                entity.getCreatedAt(),
                entity.getPublishedAt()
        );
    }

    private static OutboxEventJpaEntity toEntity(OutboxEvent event) {
        return new OutboxEventJpaEntity(
                event.getId(),
                event.getAggregateId(),
                event.getEventType(),
                event.getPayload(),
                event.getCreatedAt(),
                event.getPublishedAt()
        );
    }
}
