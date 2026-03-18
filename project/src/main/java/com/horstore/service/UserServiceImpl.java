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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           EmailService emailService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /*
    ===============================
    REGISTER USER
    ===============================
     */

    @Override
    @Transactional
    public void registerNewUser(UserRegistrationDto dto) {

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());

        user.setIsActive(false);

        String token = UUID.randomUUID().toString();
        user.setVerificationCode(token);

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setAuthProvider("local");

        Role customerRole = roleRepository.findByRoleName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("ROLE_CUSTOMER not found"));

        if (user.getRoles() == null)
            user.setRoles(new HashSet<>());

        user.getRoles().add(customerRole);

        userRepository.save(user);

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

    /*
    ===============================
    ADMIN USER MANAGEMENT
    ===============================
     */

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> getUserById(Integer id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional
    public void saveUser(User user, String roleName) {

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        Role role = roleRepository.findByRoleName("ROLE_" + roleName)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        user.setRoles(new HashSet<>());
        user.getRoles().add(role);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void toggleUserStatus(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setIsActive(!user.getIsActive());

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Integer id) {

        userRepository.deleteById(id);
    }
}