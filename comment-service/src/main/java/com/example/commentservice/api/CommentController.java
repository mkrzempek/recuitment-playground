package com.example.commentservice.api;

import com.example.commentservice.application.CommentApplicationService;
import com.example.commentservice.application.CreateCommentCommand;
import com.example.commentservice.domain.Comment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
/**
 * HTTP adapter for the comment bounded context.
 *
 * In onion architecture controllers translate transport concerns into application
 * commands so the domain model remains framework-agnostic.
 */
public class CommentController {
    private final CommentApplicationService commentService;

    public CommentController(CommentApplicationService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public Comment createComment(@RequestBody CreateCommentRequest request) {
        return create(request, request.getPostId());
    }

    @PostMapping("/posts/{postId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public Comment createCommentForPost(@PathVariable String postId,
                                        @RequestBody CreateCommentRequest request) {
        return create(request, postId);
    }

    private Comment create(CreateCommentRequest request, String postId) {
        return commentService.createComment(new CreateCommentCommand(
                postId, request.getAuthor(), request.getContent()));
    }

    @GetMapping("/comments")
    public List<Comment> getComments() {
        return commentService.getComments();
    }

    @GetMapping("/comments/{id}")
    public Comment getComment(@PathVariable UUID id) {
        return commentService.getComment(id);
    }

    @GetMapping("/comments/post/{postId}")
    public List<Comment> getCommentsForPost(@PathVariable String postId) {
        return commentService.getCommentsForPost(postId);
    }

    @GetMapping("/posts/{postId}/comments")
    public List<Comment> getCommentsForPostAlias(@PathVariable String postId) {
        return commentService.getCommentsForPost(postId);
    }
}
