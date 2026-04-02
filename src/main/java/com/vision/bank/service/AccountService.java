package com.vision.bank.service;

import com.vision.bank.dto.AccountRequest;
import com.vision.bank.entity.Account;
import com.vision.bank.entity.AppUser;
import com.vision.bank.entity.Customer;
import com.vision.bank.exception.DuplicateResourceException;
import com.vision.bank.exception.ResourceNotFoundException;
import com.vision.bank.repository.AccountRepository;
import com.vision.bank.repository.AppUserRepository;
import com.vision.bank.repository.CustomerRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AppUserRepository appUserRepository;

    public AccountService(AccountRepository accountRepository,
                          CustomerRepository customerRepository,
                          AppUserRepository appUserRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.appUserRepository = appUserRepository;
    }

    public Account create(AccountRequest request) {
        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new DuplicateResourceException("Account number already exists");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setCurrency(request.getCurrency());
        account.setBalance(request.getInitialBalance());
        account.setStatus("ACTIVE");
        account.setCreatedAt(LocalDateTime.now());

        if (request.getCreatedByUserId() != null) {
            AppUser createdBy = appUserRepository.findById(request.getCreatedByUserId())
                .orElseThrow(() -> new ResourceNotFoundException("CreatedBy user not found"));
            account.setCreatedBy(createdBy);
        }

        return accountRepository.save(account);
    }

    public Account getById(Long id) {
        return accountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    public Account getByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }
}
