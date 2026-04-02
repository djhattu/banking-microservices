package com.vision.bank.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vision.bank.entity.ProcessedEvent;
import com.vision.bank.event.TransferEvent;
import com.vision.bank.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;


@Service
public class TransferEventService {

    private final ProcessedEventRepository processedEventRepository;
    private static final Logger log = LoggerFactory.getLogger(TransferEventService.class);

    public TransferEventService(ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public void processEvent(TransferEvent event) {
        if (processedEventRepository.existsByEventId(event.getEventId())) {
            log.info("Duplicate event ignored: {}", event.getEventId());
            return;
        }
        
        ProcessedEvent p = new ProcessedEvent();
		p.setEventId(event.getEventId());
		p.setConsumerGroup("banking-app-group");
		p.setProcessedAt(LocalDateTime.now());


        log.info("Processing transfer event {} for transferRef {}",
                event.getEventId(), event.getTransferRef() + " consumer group: banking-app-group" ) ;

        processedEventRepository.save(p);
    }
}
