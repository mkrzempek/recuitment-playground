/**
 * Comment bounded context.
 *
 * <p>This service owns the {@code Comment} aggregate lifecycle and publishes integration events
 * through Spring Modulith's transactional event publication registry. Comment state and event
 * intent are saved atomically, while broker publishing happens through infrastructure listeners.
 */
package com.example.commentservice;
