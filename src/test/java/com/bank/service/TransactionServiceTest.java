package com.bank.service;

import com.bank.dto.request.TransferRequest;
import com.bank.dto.response.TransactionResponse;
import com.bank.entity.*;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private TransactionService transactionService;

    private User testUser;
    private Account sourceAccount;
    private Account targetAccount;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .role(Role.USER)
                .build();

        sourceAccount = Account.builder()
                .id(1L)
                .accountNumber("ACC-SOURCE000001")
                .balance(new BigDecimal("1000.00"))
                .currency("USD")
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        targetAccount = Account.builder()
                .id(2L)
                .accountNumber("ACC-TARGET000002")
                .balance(new BigDecimal("200.00"))
                .currency("USD")
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void transfer_ShouldSucceed_WhenFundsAreEnough() {
        TransferRequest request = new TransferRequest();
        request.setFromAccountNumber("ACC-SOURCE000001");
        request.setToAccountNumber("ACC-TARGET000002");
        request.setAmount(new BigDecimal("300.00"));

        when(accountRepository.findByAccountNumber("ACC-SOURCE000001")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByAccountNumber("ACC-TARGET000002")).thenReturn(Optional.of(targetAccount));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArguments()[0]);

        TransactionResponse response = transactionService.transfer(request, testUser);

        assertNotNull(response);
        assertEquals(new BigDecimal("700.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("500.00"), targetAccount.getBalance());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());
    }

    @Test
    void transfer_ShouldThrow_WhenInsufficientFunds() {
        TransferRequest request = new TransferRequest();
        request.setFromAccountNumber("ACC-SOURCE000001");
        request.setToAccountNumber("ACC-TARGET000002");
        request.setAmount(new BigDecimal("9999.00"));

        when(accountRepository.findByAccountNumber("ACC-SOURCE000001")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByAccountNumber("ACC-TARGET000002")).thenReturn(Optional.of(targetAccount));

        assertThrows(InsufficientFundsException.class, () ->
                transactionService.transfer(request, testUser));
    }

    @Test
    void transfer_ShouldThrow_WhenAccountNotFound() {
        TransferRequest request = new TransferRequest();
        request.setFromAccountNumber("ACC-DOESNOTEXIST");
        request.setToAccountNumber("ACC-TARGET000002");
        request.setAmount(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("ACC-DOESNOTEXIST")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                transactionService.transfer(request, testUser));
    }
}