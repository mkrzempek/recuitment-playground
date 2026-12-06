package com.example.commentservice.application;

import com.example.commentservice.domain.Comment;
import com.example.commentservice.domain.CommentRepository;
import com.example.commentservice.domain.OutboxEvent;
import com.example.commentservice.domain.OutboxRepository;
import com.example.commentservice.domain.ModerationReplyRepository;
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
    private final ModerationReplyRepository moderationReplyRepository;

    public CommentApplicationService(CommentRepository commentRepository,
                                     OutboxRepository outboxRepository,
                                     ObjectMapper objectMapper,
                                     ModerationReplyRepository moderationReplyRepository) {
        this.commentRepository = commentRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.moderationReplyRepository = moderationReplyRepository;
    }

    @Transactional
    public CommentView createComment(CreateCommentCommand command) {
        Comment comment = Comment.add(UUID.randomUUID(), command.postId(),
                command.author(), command.content());
        Comment saved = commentRepository.save(comment);

        CommentPostedEvent event = new CommentPostedEvent(
                UUID.randomUUID(), saved.getId(), saved.getPostId(),
                saved.getAuthor(), saved.getContent());
        outboxRepository.save(new OutboxEvent(
                saved.getId(), "comment.posted", toJson(event)));
        return CommentView.from(saved);
    }

    @Transactional
    public boolean applyModeration(ModerationDecision decision) {
        return commentRepository.findById(decision.commentId())
                .map(comment -> {
                    if (!moderationReplyRepository.tryRecord(decision.eventId())) {
                        return false;
                    }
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
    public CommentView getComment(UUID id) {
        return commentRepository.findById(id)
                .map(CommentView::from)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<CommentView> getComments() {
        return commentRepository.findAll().stream()
                .map(CommentView::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CommentView> getCommentsForPost(String postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId).stream()
                .map(CommentView::from)
                .toList();
    }

    private String toJson(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize event", exception);
        }
    }
}
