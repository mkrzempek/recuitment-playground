package com.example.contentservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface SpringDataPostEventJpaRepository extends JpaRepository<PostEventJpaEntity, UUID> {
    List<PostEventJpaEntity> findByPostIdOrderByVersionAsc(Long postId);
}
