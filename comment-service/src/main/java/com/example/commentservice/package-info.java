/**
 * Comment bounded context.
 *
 * <p>This bounded context owns the comment lifecycle:
 * <ul>
 *   <li>accept new comments and keep them pending moderation;</li>
 *   <li>apply validated or blocked moderation replies exactly once;</li>
 *   <li>publish comment integration events through Spring Modulith; and</li>
 *   <li>deduplicate moderation replies transactionally.</li>
 * </ul>
 * <p>REST adapters expose the aggregate to users, application services orchestrate use cases,
 * and infrastructure adapters provide JPA and RabbitMQ integration.
 */
package com.example.commentservice;
