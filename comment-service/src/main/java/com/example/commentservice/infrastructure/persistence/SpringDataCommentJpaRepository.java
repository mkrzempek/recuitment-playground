package com.example.commentservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface SpringDataCommentJpaRepository extends JpaRepository<CommentJpaEntity, UUID> {
    List<CommentJpaEntity> findByPostIdOrderByCreatedAtDesc(String postId);
}
