package com.example.commentservice.application;

import com.example.commentservice.domain.Comment;
import com.example.commentservice.domain.CommentRepository;
import com.example.commentservice.domain.OutboxEvent;
import com.example.commentservice.domain.OutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
/**
 * Application service orchestrating comment use cases.
 *
 * This layer coordinates repositories, transactions and domain behavior while
 * keeping orchestration outside the aggregate itself.
 */
public class CommentApplicationService {
    private final CommentRepository commentRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public CommentApplicationService(CommentRepository commentRepository,
                                     OutboxRepository outboxRepository,
                                     ObjectMapper objectMapper) {
        this.commentRepository = commentRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Comment createComment(CreateCommentCommand command) {
        Comment comment = Comment.add(UUID.randomUUID(), command.postId(),
                command.author(), command.content());
        commentRepository.save(comment);

        CommentPostedEvent event = new CommentPostedEvent(
                comment.getId(), comment.getPostId(), comment.getAuthor(), comment.getContent());
        outboxRepository.save(new OutboxEvent(
                comment.getId(), "comment.posted", toJson(event)));
        return comment;
    }

    @Transactional
    public boolean applyModeration(ModerationDecision decision) {
        return commentRepository.findById(decision.commentId())
                .map(comment -> {
                    boolean changed;
                    if (decision.blocked()) {
                        changed = comment.block(decision.reason());
                    } else {
                        changed = comment.publish();
                    }
                    if (!changed) {
                        return false;
                    }

                    commentRepository.save(comment);
                    if (!decision.blocked()) {
                        CommentPublishedEvent event = new CommentPublishedEvent(
                                comment.getId(), comment.getPostId(),
                                comment.getAuthor(), comment.getContent());
                        outboxRepository.save(new OutboxEvent(
                                comment.getId(), "comment.published", toJson(event)));
                    }
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Comment getComment(UUID id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Comment> getComments() {
        return commentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Comment> getCommentsForPost(String postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }

    private String toJson(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize event", exception);
        }
    }
}
