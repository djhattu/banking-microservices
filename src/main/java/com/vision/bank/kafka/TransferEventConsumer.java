package com.vision.bank.kafka;

import com.vision.bank.entity.Account;
import com.vision.bank.entity.ProcessedEvent;
import com.vision.bank.event.TransferEvent;
import com.vision.bank.repository.AccountRepository;
import com.vision.bank.repository.ProcessedEventRepository;
import com.vision.bank.service.MailService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class TransferEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransferEventConsumer.class);

    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;
    private final MailService mail;
	private final AccountRepository accounts;

    public TransferEventConsumer(ProcessedEventRepository processedEventRepository,
                                 ObjectMapper objectMapper, AccountRepository accounts, MailService mail) {
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
        this.accounts =  accounts;
        this.mail = mail; 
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
                log.warn("Duplicate event detected. Skipping processing. eventId={}", event.getEventId());
                
                acknowledgment.acknowledge();
                return;
            }


			Account from = accounts.findByAccountNumber(event.getFromAccount()).orElse(null);
			Account to = accounts.findByAccountNumber(event.getToAccount()).orElse(null);
			if (from != null && from.getCustomer() != null && from.getCustomer().getEmail() != null) {
				mail.sendTransferNotification(from.getCustomer().getEmail(),
						"Debit Alert - Transfer " + event.getTransferRef(),
						"An amount of " + event.getAmount() + " " + event.getCurrency() + " was debited from account "
								+event.getFromAccount() + " to " + event.getToAccount() + ".");
			}
			if (to != null && to.getCustomer() != null && to.getCustomer().getEmail() != null) {
				mail.sendTransferNotification(to.getCustomer().getEmail(),
						"Credit Alert - Transfer " + event.getTransferRef(),
						"An amount of " + event.getAmount() + " " + event.getCurrency() + " was credited into account "
								+ event.getToAccount() + " from " + event.getFromAccount() + ".");
			}
			
			log.info("Transfer notification emails sent successfully. eventId={}", event.getEventId());

			ProcessedEvent p = new ProcessedEvent();
			p.setEventId(event.getEventId());
			p.setConsumerGroup("banking-app-group");
			p.setProcessedAt(LocalDateTime.now());

			log.info("Processing transfer event {} for transferRef {}", event.getEventId(), event.getTransferRef());

            processedEventRepository.save(p);
            acknowledgment.acknowledge();
            
            log.info("Event marked as processed. eventId={}", event.getEventId());
            

        } catch (Exception e) {
        	log.error("Failed to consume transfer event. payload={}", record.value(), e);
            throw new RuntimeException("Failed to process transfer event", e);
        }
    }
}
