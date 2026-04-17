package com.fooddelivery.service;

import com.fooddelivery.dto.AuthResponse;
import com.fooddelivery.dto.LoginRequest;
import com.fooddelivery.model.UserAccount;
import com.fooddelivery.model.UserRole;
import com.fooddelivery.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;

    public UserAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount register(String username, String password, UserRole role, Long linkedEntityId) {
        userAccountRepository.findByUsernameAndRole(username, role).ifPresent(existing -> {
            throw new IllegalArgumentException("Username already exists for role " + role);
        });

        UserAccount userAccount = new UserAccount();
        userAccount.setUsername(username);
        userAccount.setPassword(password);
        userAccount.setRole(role);
        userAccount.setLinkedEntityId(linkedEntityId);
        return userAccountRepository.save(userAccount);
    }

    public AuthResponse login(LoginRequest request) {
        UserAccount user = userAccountRepository.findByUsernameAndRole(request.getUsername(), request.getRole())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        return new AuthResponse("Login successful", user);
    }
}
