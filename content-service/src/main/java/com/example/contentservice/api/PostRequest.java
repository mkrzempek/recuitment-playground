package com.example.contentservice.api;

public record PostRequest(String title, String body, String content, String author) {
    public String bodyOrContent() {
        if (body != null && !body.isBlank()) {
            return body;
        }
        return content;
    }
}
