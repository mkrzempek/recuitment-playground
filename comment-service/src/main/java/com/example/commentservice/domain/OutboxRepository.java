package com.example.commentservice.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repository abstraction for durable outbox records.
 *
 * Separating this repository clarifies that integration reliability is a first-class
 * part of the domain transaction boundary.
 */
public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findTop50ByPublishedAtIsNullOrderByCreatedAtAsc();
}
