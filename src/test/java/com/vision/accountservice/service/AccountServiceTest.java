
package com.vision.accountservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import com.vision.bank.dto.AccountRequest;
import com.vision.bank.entity.Account;
import com.vision.bank.repository.AccountRepository;
import com.vision.bank.service.AccountService;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private AccountRequest accountRequest;
    private Account account;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        accountRequest = new AccountRequest();
        accountRequest.setCustomerName("Davinder");
     //   account.setAccountNumber("ACC1001");
        accountRequest.setAccountType("SAVINGS");
        accountRequest.setInitialBalance(new BigDecimal("1000"));
        
        account = new Account();
        account.setCustomerName("Davinder");
     //   account.setAccountNumber("ACC1001");
        account.setAccountType("SAVINGS");
        account.setBalance(new BigDecimal("1000"));
    }

    @Test
    void testCreateAccount_success() {
        when(accountRepository.existsByAccountNumber("ACC1001")).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        Account result = accountService.createAccount(accountRequest);

        assertNotNull(result);
        assertEquals("ACC1001", result.getAccountNumber());
    }

    @Test
    void testCreateAccount_duplicate() {
        when(accountRepository.existsByAccountNumber("ACC1001")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> accountService.createAccount(accountRequest));

        assertEquals("Account exists", ex.getMessage());
    }

    @Test
    void testDeposit() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        Account result = accountService.deposit(1L, new BigDecimal("500"));

        assertEquals(new BigDecimal("1500"), result.getBalance());
    }

    @Test
    void testWithdraw_success() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        Account result = accountService.withdraw(1L, new BigDecimal("500"));

        assertEquals(new BigDecimal("500"), result.getBalance());
    }

    @Test
    void testWithdraw_insufficientBalance() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> accountService.withdraw(1L, new BigDecimal("2000")));

        assertEquals("Insufficient", ex.getMessage());
    }
}
