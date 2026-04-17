package com.fooddelivery.repository;

import com.fooddelivery.model.UserAccount;
import com.fooddelivery.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsernameAndRole(String username, UserRole role);
}
