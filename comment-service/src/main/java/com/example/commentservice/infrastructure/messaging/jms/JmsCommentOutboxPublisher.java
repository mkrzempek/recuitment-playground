package com.example.commentservice.infrastructure.messaging.jms;

import com.example.commentservice.domain.OutboxEvent;
import com.example.commentservice.domain.OutboxRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "messaging.transport", havingValue = "jms")
/**
 * JMS publisher for comment outbox events.
 */
public class JmsCommentOutboxPublisher {
    private final OutboxRepository outboxRepository;
    private final JmsTemplate jmsTemplate;

    public JmsCommentOutboxPublisher(OutboxRepository outboxRepository,
                                     JmsTemplate jmsTemplate) {
        this.outboxRepository = outboxRepository;
        this.jmsTemplate = jmsTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.publish-delay-ms:1000}")
    public void publishPendingEvents() {
        for (OutboxEvent event : outboxRepository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            jmsTemplate.convertAndSend(event.getEventType(), event.getPayload());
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
