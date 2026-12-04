package com.expensetracker.backend.repository;

import com.expensetracker.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    // ✅ Add this line to fix the error
    boolean existsByEmail(String email);

    Optional<User> findByResetTokenHash(String resetTokenHash);
}
