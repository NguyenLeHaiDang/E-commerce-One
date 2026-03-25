package com.horstore.service;

import com.horstore.dto.UserDto;
import com.horstore.dto.UserRegistrationDto;
import com.horstore.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    // Registration
    void registerNewUser(UserRegistrationDto dto);

    // Profile Management
    User findByEmail(String email);
    void updateUserProfile(String email, String fullName, String phone, String address);
    void updateUserPassword(String email, String rawPassword);

    // Admin Management (Entities)
    List<User> getAllUsers();
    Optional<User> getUserById(Integer id);
    void saveUser(User user, String roleName);
    void toggleUserStatus(Integer id);
    void deleteUser(Integer id);

    // Admin Management (DTOs)
    List<UserDto> getAllUserDtos();
    UserDto saveOrUpdateAdmin(UserDto dto);
    void setUserStatus(Integer id, boolean status);
}