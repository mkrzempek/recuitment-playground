package com.example.commentservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

@org.jmolecules.ddd.annotation.Repository
interface SpringDataModerationReplyInboxJpaRepository
        extends JpaRepository<ModerationReplyInboxJpaEntity, UUID> {
}
