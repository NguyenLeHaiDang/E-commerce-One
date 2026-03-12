package com.horstore.service;

import com.horstore.dto.UserRegistrationDto;
import com.horstore.entity.Role;
import com.horstore.entity.User;
import com.horstore.repository.RoleRepository;
import com.horstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Service
public class AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Transactional
    public void register(UserRegistrationDto req) {
        // 1. Validation: Unique Email
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("This email is already registered.");
        }

        // 2. Validation: Password Strength (>6 chars, 1 number, 1 capital letter)
        String password = req.getPassword();
        String passwordRegex = "^(?=.*[A-Z])(?=.*\\d).{7,}$";
        if (!password.matches(passwordRegex)) {
            throw new RuntimeException("Password must be at least 7 characters, include 1 number and 1 capital letter.");
        }

        // 3. Mapping and Saving
        User user = new User();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());
        user.setIsActive(true);
        user.setPassword(passwordEncoder.encode(password));
        user.setAuthProvider("local");

        Role customerRole = roleRepository.findByRoleName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Error: ROLE_CUSTOMER not found."));

        if (user.getRoles() == null) user.setRoles(new HashSet<>());
        user.getRoles().add(customerRole);

        userRepository.save(user);
    }

    public void updatePassword(String email, String newPassword) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        });
    }
}