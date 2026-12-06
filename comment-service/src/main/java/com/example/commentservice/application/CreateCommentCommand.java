package com.example.commentservice.application;

/**
 * Command carrying user intent to create a comment.
 *
 * Commands make application boundaries explicit and prevent controllers from depending on
 * aggregate internals. A successful command creates a PENDING comment and registers the
 * corresponding CommentPostedEvent in the same application transaction.
 */
public record CreateCommentCommand(String postId, String author, String content) {
}
