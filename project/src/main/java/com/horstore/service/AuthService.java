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
        // 1. Unique Email Check
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("This email is already associated with an account.");
        }

        // 2. Password Complexity Check (>6 chars, 1 Number, 1 Uppercase)
        String password = req.getPassword();
        if (password == null || !password.matches("^(?=.*[A-Z])(?=.*\\d).{7,}$")) {
            throw new RuntimeException("Password must be at least 7 characters, include 1 uppercase letter and 1 number.");
        }

        // 3. Mapping
        User user = new User();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());
        user.setIsActive(true);
        user.setAuthProvider("local");
        user.setPassword(passwordEncoder.encode(password));

        Role customerRole = roleRepository.findByRoleName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Error: Default Role not found."));

        if (user.getRoles() == null) user.setRoles(new HashSet<>());
        user.getRoles().add(customerRole);

        userRepository.save(user);
    }

    @Transactional
    public void updatePassword(String email, String newPassword) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        });
    }
}