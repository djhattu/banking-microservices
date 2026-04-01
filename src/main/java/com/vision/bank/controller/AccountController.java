package com.vision.bank.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.vision.bank.dto.AccountRequest;
import com.vision.bank.entity.Account;
import com.vision.bank.service.AccountService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
	private final AccountService service;

	public AccountController(AccountService s){this.service=s;}

	@PostMapping
	public Account create(@Valid @RequestBody AccountRequest request) {
	    return service.createAccount(request);
	}

	@GetMapping("/{id}")
	public Account get(@PathVariable Long id){return service.get(id);}

	@GetMapping
	public List<Account> all(){return service.all();}

	@PostMapping("/{id}/deposit")
	public Account deposit(@PathVariable Long id,@RequestParam BigDecimal amt){
		return service.deposit(id,amt);
	}

	@PostMapping("/{id}/withdraw")
	public Account withdraw(@PathVariable Long id,@RequestParam BigDecimal amt){
		return service.withdraw(id,amt);
	}
}
