package com.example.commentservice.api;

/**
 * Transport DTO for creating a comment.
 *
 * A dedicated request object isolates API payload shape from domain entities, which
 * keeps aggregate invariants independent from web serialization concerns.
 */
public class CreateCommentRequest {
    private String postId;
    private String post_id;
    private String author;
    private String authorName;
    private String userName;
    private String content;
    private String text;
    private String body;

    public String getPostId() {
        return postId != null ? postId : post_id;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public void setPost_id(String postId) {
        this.post_id = postId;
    }

    public String getAuthor() {
        if (author != null) {
            return author;
        }
        if (authorName != null) {
            return authorName;
        }
        return userName;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getContent() {
        if (content != null) {
            return content;
        }
        if (text != null) {
            return text;
        }
        return body;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
