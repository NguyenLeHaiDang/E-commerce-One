package com.horstore.service;

import com.horstore.dto.UserRegistrationDto;
import com.horstore.entity.Role;
import com.horstore.entity.User;
import com.horstore.repository.RoleRepository;
import com.horstore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;

@Service
public class UserService { // Logic only, no "implements UserDetailsService"

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void registerNewUser(UserRegistrationDto dto) {
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());

        // 1. Account starts as inactive until email is verified
        user.setIsActive(false);

        // 2. Generate a unique verification token
        String token = java.util.UUID.randomUUID().toString();
        user.setVerificationCode(token);

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setAuthProvider("local");

        Role customerRole = roleRepository.findByRoleName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Error: ROLE_CUSTOMER not found."));

        if (user.getRoles() == null) user.setRoles(new HashSet<>());
        user.getRoles().add(customerRole);

        userRepository.save(user);

        // 3. Send the activation email in English
        String activationLink = "http://localhost:8081/verify?token=" + token;

        String subject = "Verify Your Horstore Elite Account";
        String body = "Dear " + user.getFullName() + ",\n\n"
                + "Thank you for joining Horstore! To access your elite collection, "
                + "please verify your account by clicking the link below:\n\n"
                + activationLink + "\n\n"
                + "If you did not create this account, please ignore this email.\n"
                + "Best regards,\nThe Horstore Team";

        emailService.sendEmail(user.getEmail(), subject, body);
    }
}