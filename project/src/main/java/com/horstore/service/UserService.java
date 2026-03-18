package com.horstore.service;

import com.horstore.dto.UserRegistrationDto;
import com.horstore.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    // register
    void registerNewUser(UserRegistrationDto dto);

    // admin management
    List<User> getAllUsers();

    Optional<User> getUserById(Integer id);

    void saveUser(User user, String roleName);

    void toggleUserStatus(Integer id);

    void deleteUser(Integer id);
}