/**
 * Event-store persistence adapters for content repositories.
 *
 * <p>PostEventJpaEntity is an append-only event-record projection. Repository adapters replay
 * ordered post events to reconstruct aggregate state and enforce the post ID/version constraint.
 */
package com.example.contentservice.infrastructure.persistence;
