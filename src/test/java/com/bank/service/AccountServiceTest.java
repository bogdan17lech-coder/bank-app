package com.bank.service;

import com.bank.dto.request.CreateAccountRequest;
import com.bank.dto.response.AccountResponse;
import com.bank.entity.Account;
import com.bank.entity.Role;
import com.bank.entity.User;
import com.bank.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .role(Role.USER)
                .build();
    }

    @Test
    void createAccount_ShouldReturnAccountResponse() {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setCurrency("USD");

        Account savedAccount = Account.builder()
                .id(1L)
                .accountNumber("ACC-123456789012")
                .balance(BigDecimal.ZERO)
                .currency("USD")
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        AccountResponse response = accountService.createAccount(request, testUser);

        assertNotNull(response);
        assertEquals("USD", response.getCurrency());
        assertEquals(BigDecimal.ZERO, response.getBalance());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void getMyAccounts_ShouldReturnListOfAccounts() {
        Account account = Account.builder()
                .id(1L)
                .accountNumber("ACC-123456789012")
                .balance(new BigDecimal("500.00"))
                .currency("USD")
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findByOwner(testUser)).thenReturn(List.of(account));

        List<AccountResponse> result = accountService.getMyAccounts(testUser);

        assertEquals(1, result.size());
        assertEquals("ACC-123456789012", result.get(0).getAccountNumber());
    }
}