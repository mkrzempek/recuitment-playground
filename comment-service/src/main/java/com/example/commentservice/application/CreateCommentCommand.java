package com.example.commentservice.application;

public record CreateCommentCommand(String postId, String author, String content) {
}
