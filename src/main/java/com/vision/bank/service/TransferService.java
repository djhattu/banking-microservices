package com.vision.bank.service;

import com.vision.bank.dto.TransferRequest;
import com.vision.bank.dto.TransferResponse;
import com.vision.bank.entity.Account;
import com.vision.bank.entity.IdempotencyRecord;
import com.vision.bank.entity.OutboxEvent;
import com.vision.bank.entity.Transfer;
import com.vision.bank.event.TransferEvent;
import com.vision.bank.exception.BusinessException;
import com.vision.bank.repository.AccountRepository;
import com.vision.bank.repository.IdempotencyRepository;
import com.vision.bank.repository.OutboxRepository;
import com.vision.bank.repository.TransferRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class TransferService {
	
	private static final Logger logger = LoggerFactory.getLogger(TransferService.class);

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final OutboxRepository outboxRepository;
    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;
    private final String groupId; 

    public TransferService(AccountRepository accountRepository,
                           TransferRepository transferRepository,
                           OutboxRepository outboxRepository,
                           IdempotencyRepository idempotencyRepository,
                           ObjectMapper objectMapper,
                           @Value("${spring.kafka.consumer.group-id}") String groupId) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.outboxRepository = outboxRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.objectMapper = objectMapper;
        this.groupId = groupId; 
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request, String idempotencyKey) {
        
    	
    	validateRequest(request, idempotencyKey);

        String requestHash = calculateRequestHash(request);
        IdempotencyRecord existing = idempotencyRepository.findByIdempotencyKey(idempotencyKey).orElse(null);

        if (existing != null) {
            validateSameRequest(existing, requestHash);

            if ("COMPLETED".equals(existing.getStatus())) {
                return readResponse(existing.getResponsePayload());
            }
            if ("IN_PROGRESS".equals(existing.getStatus())) {
                throw new IllegalStateException("Request is already being processed");
            }
        }
        
        //Same timestamp for idempotencyRecord, tranfer, transferEvent and outboxEvent, so data is consistent
        LocalDateTime now = LocalDateTime.now();

        IdempotencyRecord idempotencyRecord = existing == null ? 
        		createInProgressRecord(idempotencyKey, requestHash, now) : existing;

        Account from = accountRepository.findByAccountNumberForUpdate(request.getFromAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));

        Account to = accountRepository.findByAccountNumberForUpdate(request.getToAccount())
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));

        BigDecimal amount = request.getAmount();
        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        accountRepository.save(from);
        accountRepository.save(to);

        String transferRef = "TXN-" + UUID.randomUUID();
        
       

        Transfer transfer = new Transfer();
        transfer.setTransferRef(transferRef);
        transfer.setFromAccount(from.getAccountNumber());
        transfer.setToAccount(to.getAccountNumber());
        transfer.setAmount(amount);
        transfer.setStatus("COMPLETED");
        transfer.setCreatedAt(now);
        transferRepository.save(transfer);

        TransferEvent event = new TransferEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setTransferRef(transferRef);
        event.setFromAccount(from.getAccountNumber());
        event.setToAccount(to.getAccountNumber());
        event.setAmount(amount);
        event.setStatus("COMPLETED");
        event.setTimestamp(now);

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventId(event.getEventId());
        outboxEvent.setAggregateType("TRANSFER");
        outboxEvent.setAggregateId(transferRef);
        outboxEvent.setEventType("TRANSFER_COMPLETED");
        outboxEvent.setPayload(writeJson(event));
        outboxEvent.setStatus("NEW");
        outboxEvent.setCreatedAt(now);
        outboxRepository.save(outboxEvent);

        TransferResponse response = new TransferResponse(
                transferRef,
                from.getAccountNumber(),
                to.getAccountNumber(),
                amount,
                "COMPLETED"
        );

        idempotencyRecord.setStatus("COMPLETED");
        idempotencyRecord.setResponsePayload(writeJson(response));
        idempotencyRepository.save(idempotencyRecord);

        return response;
    }

    private void validateRequest(TransferRequest request, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key header is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Transfer amount must be greater than zero");
        }

        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new BusinessException("From and to account cannot be the same");
        }
     
    }

    private void validateSameRequest(IdempotencyRecord existing, String requestHash) {
        if (!existing.getRequestHash().equals(requestHash)) {
            throw new IllegalArgumentException("Idempotency key already used with different request");
        }
    }

    private IdempotencyRecord createInProgressRecord(String idempotencyKey, String requestHash, LocalDateTime now) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setIdempotencyKey(idempotencyKey);
        record.setRequestHash(requestHash);
        record.setConsumerGroup(groupId);
        record.setStatus("IN_PROGRESS");
        record.setCreatedAt(now);
        return idempotencyRepository.save(record);
    }

    private String calculateRequestHash(TransferRequest request) {
        try {
            String raw = request.getFromAccount() + "|" + request.getToAccount() + "|" + request.getAmount();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException("Unable to calculate request hash", e);
        }
    }

    private String writeJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Unable to serialize JSON", e);
        }
    }

    private TransferResponse readResponse(String json) {
        try {
            return objectMapper.readValue(json, TransferResponse.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Unable to deserialize stored response", e);
        }
    }
}
