package com.bank.controller;

import com.bank.entity.User;
import com.bank.service.AccountService;
import com.bank.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

    private final UserService userService;
    private final AccountService accountService;

    @DeleteMapping("/me")
    @Operation(summary = "Delete my profile")
    public ResponseEntity<Void> deleteMyProfile(@AuthenticationPrincipal User currentUser) {
        userService.deleteMyAccount(currentUser);
        return ResponseEntity.noContent().build();
    }
}