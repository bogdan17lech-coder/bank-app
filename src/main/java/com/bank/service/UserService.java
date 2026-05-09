package com.bank.service;

import com.bank.entity.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public void deleteMyAccount(User currentUser) {
        boolean hasAccounts = !accountRepository.findByOwner(currentUser).isEmpty();

        if (hasAccounts) {
            throw new IllegalArgumentException("Cannot delete profile while you have active accounts. Delete all accounts first.");
        }

        userRepository.delete(currentUser);
    }
}