package com.example.contentservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataPostJpaRepository extends JpaRepository<PostJpaEntity, Long> {
}
