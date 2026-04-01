package com.vision.bank.repository;

import com.vision.bank.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {
    
	boolean existsByEventId(String eventId);
    
    
}
