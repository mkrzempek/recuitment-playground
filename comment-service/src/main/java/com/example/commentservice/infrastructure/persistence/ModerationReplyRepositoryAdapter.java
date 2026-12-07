package com.example.commentservice.infrastructure.persistence;

import com.example.commentservice.domain.ModerationReplyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@org.jmolecules.ddd.annotation.Repository
class ModerationReplyRepositoryAdapter implements ModerationReplyRepository {
    private final SpringDataModerationReplyInboxJpaRepository repository;

    ModerationReplyRepositoryAdapter(SpringDataModerationReplyInboxJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean tryRecord(UUID eventId) {
        if (eventId == null || repository.existsById(eventId)) {
            return false;
        }
        try {
            repository.saveAndFlush(new ModerationReplyInboxJpaEntity(eventId));
            return true;
        } catch (DataIntegrityViolationException exception) {
            return false;
        }
    }
}
