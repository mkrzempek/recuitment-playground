package com.example.commentservice.infrastructure.messaging.amqp;

import com.example.commentservice.domain.OutboxEvent;
import com.example.commentservice.domain.OutboxRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "amqp", matchIfMissing = true)
/**
 * Infrastructure publisher that forwards persisted outbox events to RabbitMQ.
 *
 * Publishing outside the main transaction keeps writes fast while preserving
 * reliability via durable outbox state.
 */
public class CommentOutboxPublisher {
    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    public CommentOutboxPublisher(OutboxRepository outboxRepository,
                                  RabbitTemplate rabbitTemplate) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.publish-delay-ms:1000}")
    public void publishPendingEvents() {
        for (OutboxEvent event : outboxRepository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE, event.getEventType(), event.getPayload());
            markPublished(event.getId());
        }
    }

    @Transactional
    public void markPublished(java.util.UUID eventId) {
        outboxRepository.findById(eventId).ifPresent(event -> {
            event.markPublished();
            outboxRepository.save(event);
        });
    }
}
