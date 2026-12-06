/**
 * Comment bounded context.
 *
 * <p>This service owns the {@code Comment} aggregate lifecycle and the transactional outbox.
 * It demonstrates DDD aggregate transaction boundaries: comment state and emitted intent are
 * saved atomically, while broker publishing happens through infrastructure adapters.
 */
package com.example.commentservice;
