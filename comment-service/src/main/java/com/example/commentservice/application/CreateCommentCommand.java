package com.example.commentservice.application;

/**
 * Command carrying user intent to create a comment.
 *
 * Commands make application boundaries explicit and prevent controllers from
 * depending on aggregate internals.
 */
public record CreateCommentCommand(String postId, String author, String content) {
}
