package com.bank.controller;

import com.bank.dto.request.CreateAccountRequest;
import com.bank.dto.request.DepositWithdrawRequest;
import com.bank.dto.response.AccountResponse;
import com.bank.entity.User;
import com.bank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Account management endpoints")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @Operation(summary = "Create a new bank account")
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountService.createAccount(request, currentUser));
    }

    @GetMapping
    @Operation(summary = "Get all my accounts")
    public ResponseEntity<List<AccountResponse>> getMyAccounts(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountService.getMyAccounts(currentUser));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountService.getAccountById(id, currentUser));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete my account by ID")
    public ResponseEntity<Void> deleteAccount(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        accountService.deleteAccount(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
