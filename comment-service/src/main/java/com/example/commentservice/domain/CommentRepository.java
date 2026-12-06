package com.example.commentservice.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository abstraction for loading and storing Comment aggregates.
 *
 * DDD repositories model collection-like access for aggregates and hide storage
 * technology from application and domain logic.
 */
public interface CommentRepository {
    Comment save(Comment comment);

    Optional<Comment> findById(UUID id);

    List<Comment> findAll();

    List<Comment> findByPostIdOrderByCreatedAtDesc(String postId);
}
