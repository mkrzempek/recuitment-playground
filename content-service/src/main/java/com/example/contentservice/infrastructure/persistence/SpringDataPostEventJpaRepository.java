package com.example.contentservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

@org.jmolecules.ddd.annotation.Repository
interface SpringDataPostEventJpaRepository extends JpaRepository<PostEventJpaEntity, UUID> {
    List<PostEventJpaEntity> findByPostIdOrderByVersionAsc(Long postId);

    @Query("select distinct e.postId from PostEventJpaEntity e order by e.postId")
    List<Long> findDistinctPostIds();
}
