package com.vision.bank.controller;

import com.vision.bank.dto.TransferRequest;
import com.vision.bank.dto.TransferResponse;
import com.vision.bank.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {

        TransferResponse response = transferService.transfer(request, idempotencyKey);
        return ResponseEntity.ok(response);
    }
}
