package com.vision.bank.controller;

import com.vision.bank.dto.AccountRequest;
import com.vision.bank.entity.Account;
import com.vision.bank.service.AccountService;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
	
	private static final Logger logger = LoggerFactory.getLogger(AccountController.class);

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<Account> create(@Valid @RequestBody AccountRequest request) {
    	logger.info("Create Account request received: customerId={}, accountNumber={}, type={}, currency={}",
                request.getCustomerId(),
                maskAccount(request.getAccountNumber()),
                request.getAccountType(),
                request.getCurrency());
        return ResponseEntity.ok(accountService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getById(@PathVariable Long id) {
    	logger.info("getById  request received: id={}",id);
        return ResponseEntity.ok(accountService.getById(id));
    }

    @GetMapping("/account-number/{accountNumber}")
    public ResponseEntity<Account> getByAccountNumber(@PathVariable String accountNumber) {
     	logger.info("getByAccountNumber  request received: accountNumber={}", maskAccount(accountNumber));
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }
    
    private String maskAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 4) return "****";
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
}
