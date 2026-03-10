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

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerNewUser(UserRegistrationDto dto) {
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());

        // Critical: Set to true so user isn't locked out immediately
        user.setIsActive(true);

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setAuthProvider("local");

        Role customerRole = roleRepository.findByRoleName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Error: ROLE_CUSTOMER not found."));

        if (user.getRoles() == null) user.setRoles(new HashSet<>());
        user.getRoles().add(customerRole);

        userRepository.save(user);
    }
}