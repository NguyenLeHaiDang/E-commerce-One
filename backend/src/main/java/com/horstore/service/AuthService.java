package com.horstore.service;

import com.horstore.entity.User;
import com.horstore.entity.Role;
import com.horstore.repository.UserRepository;
import com.horstore.repository.RoleRepository; // Cần import thêm
import com.horstore.dto.UserRegistrationDto; // Dùng đúng tên DTO của bạn
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder; // Dùng Bean từ SecurityConfig thay vì new trực tiếp

    @Transactional
    public void register(UserRegistrationDto req) {
        User user = new User();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());

        // 1. Đổi setPasswordHash thành setPassword
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setAuthProvider("local");

        // 2. Logic gán Role chuẩn Many-to-Many
        Role customerRole = roleRepository.findByRoleName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy ROLE_CUSTOMER trong database."));

        // Gọi hàm getRoles().add() đã khởi tạo HashSet ở Entity User
        user.getRoles().add(customerRole);

        userRepository.save(user);
    }

    public boolean checkPassword(String plain, String hashed) {
        return passwordEncoder.matches(plain, hashed);
    }

    public void updatePassword(String email, String newPassword) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        });
    }
}