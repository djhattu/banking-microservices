package com.vision.bank.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vision.bank.dto.AccountRequest;
import com.vision.bank.entity.Account;
import com.vision.bank.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {
	private final AccountRepository accountRepository;

	public AccountService(AccountRepository repo){
		this.accountRepository=repo;
	}

	@Transactional
	public Account createAccount(AccountRequest request) {

	    if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
	        throw new IllegalArgumentException("Account number already exists");
	    }

	    Account account = new Account();
	    account.setCustomerName(request.getCustomerName());
	    account.setAccountNumber(request.getAccountNumber());
	    account.setAccountType(request.getAccountType().toUpperCase());
	    account.setBalance(request.getInitialBalance());

	    return accountRepository.save(account);
	}

	public Account get(Long id){
		return accountRepository.findById(id).orElseThrow();
	}

	public List<Account> all(){
		return accountRepository.findAll();
	}

	@Transactional
	public Account deposit(Long id, BigDecimal amt){
		Account a = get(id);
		a.setBalance(a.getBalance().add(amt));
		return accountRepository.save(a);
	}

	@Transactional
	public Account withdraw(Long id, BigDecimal amt){
		Account a = get(id);
		if(a.getBalance().compareTo(amt)<0)
			throw new RuntimeException("Insufficient");
		a.setBalance(a.getBalance().subtract(amt));
		return accountRepository.save(a);
	}
}
