package com.example.commentservice.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository abstraction for durable outbox records.
 *
 * Separating this repository clarifies that integration reliability is a first-class
 * part of the domain transaction boundary.
 */
public interface OutboxRepository {
    OutboxEvent save(OutboxEvent event);

    Optional<OutboxEvent> findById(UUID id);

    List<OutboxEvent> findTop50ByPublishedAtIsNullOrderByCreatedAtAsc();
}
