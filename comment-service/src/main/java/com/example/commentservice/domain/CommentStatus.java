package com.example.commentservice.domain;

/**
 * Allowed lifecycle states of the Comment aggregate.
 *
 * An explicit enum makes state-machine transitions readable and protects against
 * invalid ad-hoc string statuses.
 */
public enum CommentStatus {
    PENDING,
    PUBLISHED,
    BLOCKED
}
