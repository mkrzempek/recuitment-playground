package com.example.commentservice.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jmolecules.ddd.annotation.Repository;

/**
 * Repository abstraction for loading and storing Comment aggregates.
 *
 * DDD repositories model collection-like access for aggregates and hide storage
 * technology from application and domain logic.
 */
@Repository
public interface CommentRepository {
    Comment save(Comment comment);

    Optional<Comment> findById(UUID id);

    List<Comment> findAll();

    List<Comment> findByPostIdOrderByCreatedAtDesc(String postId);
}
