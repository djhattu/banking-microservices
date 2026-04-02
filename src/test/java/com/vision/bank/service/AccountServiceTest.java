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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private AccountService accountService;

    private AccountRequest accountRequest;
    private Customer customer;
    private AppUser appUser;

    @BeforeEach
    void setUp() {
        accountRequest = new AccountRequest();
        accountRequest.setCustomerId(1L);
        accountRequest.setAccountNumber("ACC10001");
        accountRequest.setAccountType("SAVINGS");
        accountRequest.setCurrency("CAD");
        accountRequest.setInitialBalance(new BigDecimal("5000.00"));
        accountRequest.setCreatedByUserId(10L);

        customer = new Customer();
        customer.setId(1L);
        customer.setCustomerCode("CUST1001");
        customer.setFirstName("John");

        appUser = new AppUser();
        appUser.setId(10L);
        appUser.setUsername("admin");
    }

    @Test
    void create_shouldCreateAccountSuccessfully() {
        when(accountRepository.existsByAccountNumber("ACC10001")).thenReturn(false);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(appUserRepository.findById(10L)).thenReturn(Optional.of(appUser));

        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account saved = invocation.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        Account result = accountService.create(accountRequest);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("ACC10001", result.getAccountNumber());
        assertEquals("SAVINGS", result.getAccountType());
        assertEquals("CAD", result.getCurrency());
        assertEquals(new BigDecimal("5000.00"), result.getBalance());
        assertEquals("ACTIVE", result.getStatus());
        assertEquals(customer, result.getCustomer());
        assertEquals(appUser, result.getCreatedBy());

        verify(accountRepository).existsByAccountNumber("ACC10001");
        verify(customerRepository).findById(1L);
        verify(appUserRepository).findById(10L);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void create_shouldThrowExceptionWhenAccountNumberAlreadyExists() {
        when(accountRepository.existsByAccountNumber("ACC10001")).thenReturn(true);

        DuplicateResourceException ex = assertThrows(
                DuplicateResourceException.class,
                () -> accountService.create(accountRequest)
        );

        assertEquals("Account number already exists", ex.getMessage());
        verify(accountRepository).existsByAccountNumber("ACC10001");
        verify(customerRepository, never()).findById(anyLong());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void create_shouldThrowExceptionWhenCustomerNotFound() {
        when(accountRepository.existsByAccountNumber("ACC10001")).thenReturn(false);
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.create(accountRequest)
        );

        assertEquals("Customer not found", ex.getMessage());
        verify(accountRepository).existsByAccountNumber("ACC10001");
        verify(customerRepository).findById(1L);
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void create_shouldThrowExceptionWhenCreatedByUserNotFound() {
        when(accountRepository.existsByAccountNumber("ACC10001")).thenReturn(false);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(appUserRepository.findById(10L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.create(accountRequest)
        );

        assertEquals("CreatedBy user not found", ex.getMessage());
        verify(accountRepository).existsByAccountNumber("ACC10001");
        verify(customerRepository).findById(1L);
        verify(appUserRepository).findById(10L);
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void getById_shouldReturnAccount() {
        Account account = new Account();
        account.setId(1L);
        account.setAccountNumber("ACC10001");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        Account result = accountService.getById(1L);

        assertNotNull(result);
        assertEquals("ACC10001", result.getAccountNumber());
        verify(accountRepository).findById(1L);
    }

    @Test
    void getById_shouldThrowExceptionWhenAccountNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.getById(1L)
        );

        assertEquals("Account not found", ex.getMessage());
        verify(accountRepository).findById(1L);
    }

    @Test
    void getByAccountNumber_shouldReturnAccount() {
        Account account = new Account();
        account.setId(1L);
        account.setAccountNumber("ACC10001");

        when(accountRepository.findByAccountNumber("ACC10001")).thenReturn(Optional.of(account));

        Account result = accountService.getByAccountNumber("ACC10001");

        assertNotNull(result);
        assertEquals("ACC10001", result.getAccountNumber());
        verify(accountRepository).findByAccountNumber("ACC10001");
    }

    @Test
    void getByAccountNumber_shouldThrowExceptionWhenAccountNotFound() {
        when(accountRepository.findByAccountNumber("ACC10001")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.getByAccountNumber("ACC10001")
        );

        assertEquals("Account not found", ex.getMessage());
        verify(accountRepository).findByAccountNumber("ACC10001");
    }
}