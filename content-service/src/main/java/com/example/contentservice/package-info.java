/**
 * Content bounded context.
 *
 * <p>This context manages blog posts using an event-sourced write model and CQRS reads.
 * Posts are restored exclusively from append-only post events. The API exposes current views
 * and an audit history endpoint without leaking domain event structures into HTTP payloads.
 */
package com.example.contentservice;
