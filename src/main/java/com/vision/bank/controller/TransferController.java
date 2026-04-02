package com.vision.bank.controller;

import com.vision.bank.dto.TransferRequest;
import com.vision.bank.dto.TransferResponse;
import com.vision.bank.service.TransferService;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
	
	private static final Logger logger = LoggerFactory.getLogger(TransferController.class);

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {
    	
    	logger.info("Transfer request received. fromAccount={}, toAccount={}, amount={}",
    			maskAccount(request.getFromAccount()),maskAccount( request.getToAccount()), request.getAmount());


        TransferResponse response = transferService.transfer(request, idempotencyKey);
        return ResponseEntity.ok(response);
    }
    
    private String maskAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 4) return "****";
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
    
}
