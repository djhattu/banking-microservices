package com.vision.bank.consumer;

import com.vision.bank.entity.ProcessedEvent;
import com.vision.bank.event.TransferEvent;
import com.vision.bank.repository.ProcessedEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TransferEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransferEventConsumer.class);

    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    public TransferEventConsumer(ProcessedEventRepository processedEventRepository,
                                 ObjectMapper objectMapper) {
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topic.transfer-events}", 
    		       groupId = "${spring.kafka.consumer.group-id}",
    		       containerFactory = "kafkaListenerContainerFactory")
    @Transactional
    public void consume(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
        	
    	    String payload = record.value();
            System.out.println("🔥 Received partition=" + record.partition() +
                  ", offset=" + record.offset() +
                  ", payload=" + payload);
        	
            TransferEvent event = objectMapper.readValue(payload, TransferEvent.class);

            if (processedEventRepository.existsByEventId(event.getEventId())) {
                log.info("Duplicate event ignored: {}", event.getEventId());
                acknowledgment.acknowledge();
                return;
            }

            log.info("Processing transfer event {} for transferRef {}", event.getEventId(), event.getTransferRef());

            processedEventRepository.save(new ProcessedEvent(event.getEventId(), LocalDateTime.now()));
            acknowledgment.acknowledge();
        } catch (Exception e) {
            throw new RuntimeException("Failed to process transfer event", e);
        }
    }
}
