package com.horstore.repository;

import com.horstore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    Optional<User> findByProviderId(String providerId);
    Optional<User> findByResetToken(String resetToken);
    Optional<User> findByVerificationCode(String code);
    List<User> findByFullNameContainingIgnoreCase(String name);
    boolean existsByEmail(String email);
}