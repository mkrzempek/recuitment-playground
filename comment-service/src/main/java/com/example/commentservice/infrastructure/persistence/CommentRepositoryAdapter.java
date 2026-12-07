package com.example.commentservice.infrastructure.persistence;

import com.example.commentservice.domain.Comment;
import com.example.commentservice.domain.CommentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@org.jmolecules.ddd.annotation.Repository
class CommentRepositoryAdapter implements CommentRepository {
    private final SpringDataCommentJpaRepository repository;

    CommentRepositoryAdapter(SpringDataCommentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Comment save(Comment comment) {
        return toDomain(repository.save(toEntity(comment)));
    }

    @Override
    public Optional<Comment> findById(UUID id) {
        return repository.findById(id).map(CommentRepositoryAdapter::toDomain);
    }

    @Override
    public List<Comment> findAll() {
        return repository.findAll().stream()
                .map(CommentRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public List<Comment> findByPostIdOrderByCreatedAtDesc(String postId) {
        return repository.findByPostIdOrderByCreatedAtDesc(postId).stream()
                .map(CommentRepositoryAdapter::toDomain)
                .toList();
    }

    private static Comment toDomain(CommentJpaEntity entity) {
        return Comment.rehydrate(
                entity.getId(),
                entity.getPostId(),
                entity.getAuthor(),
                entity.getContent(),
                entity.getStatus(),
                entity.getModerationReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion()
        );
    }

    private static CommentJpaEntity toEntity(Comment comment) {
        return new CommentJpaEntity(
                comment.getId(),
                comment.getPostId(),
                comment.getAuthor(),
                comment.getContent(),
                comment.getStatus(),
                comment.getModerationReason(),
                comment.getCreatedAt(),
                comment.getUpdatedAt(),
                comment.getVersion()
        );
    }
}
