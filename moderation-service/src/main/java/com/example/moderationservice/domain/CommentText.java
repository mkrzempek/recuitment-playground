package com.example.moderationservice.domain;

public record CommentText(String value) {
    public CommentText {
        if (value == null) {
            value = "";
        }
    }

    public boolean isBlank() {
        return value.isBlank();
    }

    public String normalized() {
        return value.trim().toLowerCase(java.util.Locale.ROOT);
    }
}
