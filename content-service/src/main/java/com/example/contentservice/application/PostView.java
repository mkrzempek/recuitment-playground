package com.example.contentservice.application;

import com.example.contentservice.domain.Post;

import java.time.Instant;

public record PostView(Long id, String title, String body, String author,
                       Instant createdAt, Instant updatedAt) {
    static PostView from(Post post) {
        return new PostView(
                post.getId(),
                post.getTitle(),
                post.getBody(),
                post.getAuthor(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
