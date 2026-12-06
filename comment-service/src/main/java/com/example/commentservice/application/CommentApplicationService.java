package com.example.commentservice.application;

import com.example.commentservice.domain.Comment;
import com.example.commentservice.domain.CommentRepository;
import com.example.commentservice.domain.ModerationReplyRepository;
import org.springframework.context.ApplicationEventPublisher;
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
    private final ModerationReplyRepository moderationReplyRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CommentApplicationService(CommentRepository commentRepository,
                                     ModerationReplyRepository moderationReplyRepository,
                                     ApplicationEventPublisher eventPublisher) {
        this.commentRepository = commentRepository;
        this.moderationReplyRepository = moderationReplyRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CommentView createComment(CreateCommentCommand command) {
        Comment comment = Comment.add(UUID.randomUUID(), command.postId(),
                command.author(), command.content());
        Comment saved = commentRepository.save(comment);

        CommentPostedEvent event = new CommentPostedEvent(
                UUID.randomUUID(), saved.getId(), saved.getPostId(),
                saved.getAuthor(), saved.getContent());
        eventPublisher.publishEvent(event);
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
                        eventPublisher.publishEvent(event);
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

}
