package com.example.commentservice.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repository abstraction for loading and storing Comment aggregates.
 *
 * DDD repositories model collection-like access for aggregates and hide storage
 * technology from application and domain logic.
 */
public interface CommentRepository extends JpaRepository<Comment, UUID> {
    List<Comment> findByPostIdOrderByCreatedAtDesc(String postId);
}
