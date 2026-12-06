package com.example.contentservice.api;

import com.example.contentservice.application.PostView;

import java.time.Instant;

public record PostResponse(Long id, String title, String body, String content, String author,
                           Instant createdAt, Instant updatedAt) {
    public static PostResponse from(PostView post) {
        return new PostResponse(
                post.id(),
                post.title(),
                post.body(),
                post.body(),
                post.author(),
                post.createdAt(),
                post.updatedAt()
        );
    }
}
