package com.bank.service;

import com.bank.dto.request.DepositWithdrawRequest;
import com.bank.dto.request.TransferRequest;
import com.bank.dto.response.TransactionResponse;
import com.bank.entity.*;
import com.bank.exception.AccessDeniedException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public TransactionResponse transfer(TransferRequest request, User currentUser) {
        Account source = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found: " + request.getFromAccountNumber()));

        Account target = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Target account not found: " + request.getToAccountNumber()));

        // Only account owner can transfer from it
        if (!source.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You don't have access to account: " + request.getFromAccountNumber());
        }

        // Check same account
        if (source.getAccountNumber().equals(target.getAccountNumber())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        // Check sufficient funds
        if (source.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Available: " + source.getBalance());
        }

        // Perform transfer atomically
        source.setBalance(source.getBalance().subtract(request.getAmount()));
        target.setBalance(target.getBalance().add(request.getAmount()));

        accountRepository.save(source);
        accountRepository.save(target);

        Transaction transaction = Transaction.builder()
                .sourceAccount(source)
                .targetAccount(target)
                .amount(request.getAmount())
                .currency(source.getCurrency())
                .status(TransactionStatus.SUCCESS)
                .type(TransactionType.TRANSFER)  // добавь
                .description(request.getDescription())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        return toResponse(saved);
    }

    public Page<TransactionResponse> getHistory(String accountNumber, User currentUser, int page, int size) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        if (!account.getOwner().getId().equals(currentUser.getId())
                && currentUser.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new AccessDeniedException("You don't have access to this account's history");
        }

        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.findAllByAccount(account, pageable)
                .map(this::toResponse);
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .fromAccountNumber(t.getSourceAccount().getAccountNumber())
                .toAccountNumber(t.getTargetAccount().getAccountNumber())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .status(t.getStatus())
                .description(t.getDescription())
                .createdAt(t.getCreatedAt())
                .type(t.getType())
                .build();
    }

    @Transactional
    public TransactionResponse deposit(String accountNumber, DepositWithdrawRequest request, User currentUser) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        if (!account.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You don't have access to this account");
        }

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .sourceAccount(account)
                .targetAccount(account)
                .amount(request.getAmount())
                .currency(account.getCurrency())
                .status(TransactionStatus.SUCCESS)
                .type(TransactionType.DEPOSIT)  // добавь
                .description(request.getDescription() != null ? request.getDescription() : "Deposit")
                .build();

        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse withdraw(String accountNumber, DepositWithdrawRequest request, User currentUser) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        if (!account.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You don't have access to this account");
        }

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Available: " + account.getBalance());
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .sourceAccount(account)
                .targetAccount(account)
                .amount(request.getAmount())
                .currency(account.getCurrency())
                .status(TransactionStatus.SUCCESS)
                .type(TransactionType.WITHDRAWAL)  // добавь
                .description(request.getDescription() != null ? request.getDescription() : "Withdrawal")
                .build();

        return toResponse(transactionRepository.save(transaction));
    }

}
