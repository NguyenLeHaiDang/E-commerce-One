package com.horstore.service;

import com.horstore.dto.UserDto;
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
import java.util.stream.Collectors;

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
    ==================================================
    PHẦN 1: CODE CŨ (ĐĂNG KÝ USER CÓ GỬI EMAIL)
    ==================================================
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

        if (user.getRoles() == null) user.setRoles(new HashSet<>());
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

    /*
    ==================================================
    PHẦN 2: CODE MỚI (PHỤC VỤ ADMIN API BẰNG DTO)
    ==================================================
     */

    public List<UserDto> getAllUserDtos() {
        return userRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public UserDto saveOrUpdateAdmin(UserDto dto) {
        User user;
        if (dto.getId() != null) {
            user = userRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new RuntimeException("Email already exists!");
            }
            user = new User();
            user.setIsActive(true); // Admin tạo thì mặc định cho Active luôn
            user.setAuthProvider("local");
        }

        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());

        // ĐÃ TÍCH HỢP MÃ HÓA PASSWORD Ở ĐÂY
        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getRole() != null) {
            String roleName = dto.getRole().startsWith("ROLE_") ? dto.getRole() : "ROLE_" + dto.getRole();
            Role role = roleRepository.findByRoleName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));

            if (user.getRoles() == null) user.setRoles(new HashSet<>());
            user.getRoles().clear();
            user.getRoles().add(role);
        }

        return mapToDto(userRepository.save(user));
    }

    @Transactional
    public void setUserStatus(Integer id, boolean status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(status);
        userRepository.save(user);
    }

    private UserDto mapToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getUserId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setIsActive(user.getIsActive());

        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            dto.setRole(user.getRoles().iterator().next().getRoleName());
        }
        return dto;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    @Override
    @Transactional
    public void updateUserProfile(String email, String fullName, String phone, String address) {
        // userRepository.findByEmail returns an Optional, so we must use .orElse(null) or .get()
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            user.setFullName(fullName);
            user.setPhone(phone);
            user.setAddress(address);

            userRepository.save(user);
        }
    }

    @Override
    @Transactional
    public void updateUserPassword(String email, String rawPassword) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            // Hash the password before saving
            String encodedPassword = passwordEncoder.encode(rawPassword);
            user.setPassword(encodedPassword);
            userRepository.save(user);
        }
    }
}