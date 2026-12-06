/**
 * Moderation bounded context.
 *
 * <p>This context evaluates comment text and publishes moderation decisions. It intentionally
 * has no comment persistence: each incoming CommentPostedEvent is converted into a moderation
 * command, evaluated by domain policy, and externalized as validated or blocked reply event.
 */
package com.example.moderationservice;
