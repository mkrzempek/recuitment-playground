package com.example.commentservice.domain;

import org.jmolecules.ddd.annotation.Repository;

import java.util.UUID;

@Repository
public interface ModerationReplyRepository {
    boolean tryRecord(UUID eventId);
}
