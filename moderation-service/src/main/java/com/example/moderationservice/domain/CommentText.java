package com.example.moderationservice.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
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
