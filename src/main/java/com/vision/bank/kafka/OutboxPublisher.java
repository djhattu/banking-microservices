package com.vision.bank.kafka;

import com.vision.bank.entity.OutboxEvent;
import com.vision.bank.repository.OutboxRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxPublisher {
	
	private static final Logger logger = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topicName;

    public OutboxPublisher(OutboxRepository outboxRepository,
                           KafkaTemplate<String, String> kafkaTemplate,
                           @Value("${app.kafka.topic.transfer-events}") String topicName) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    @Scheduled(fixedDelayString = "${app.outbox.fixed-delay-ms:5000}")
    @Transactional
    public void publishOutboxEvents() {
        List<OutboxEvent> events = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc("NEW");

        for (OutboxEvent event : events) {
            try {
            	logger.info("Publishing outbox event. eventId={}, aggregateId={}, eventType={}",
                        event.getEventId(), event.getAggregateId(), event.getEventType());

                kafkaTemplate.send(topicName, event.getAggregateId(), event.getPayload()).get();
                
                logger.info("Published outbox event successfully. eventId={}", event.getEventId());

                event.setStatus("PUBLISHED");
                event.setPublishedAt(LocalDateTime.now());
            } catch (Exception e) {
                event.setStatus("FAILED");
            }
            outboxRepository.save(event);
        }
    }
}
