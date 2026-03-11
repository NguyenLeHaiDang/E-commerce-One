package com.horstore.service;

import com.horstore.entity.Role;
import com.horstore.entity.User;
import com.horstore.repository.RoleRepository;
import com.horstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String providerIdKey = registrationId.equalsIgnoreCase("google") ? "sub" : "id";
        String providerId = oAuth2User.getAttribute(providerIdKey);

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (providerId == null) {
            throw new RuntimeException("Could not find Provider ID from " + registrationId);
        }

        // 1. Find or Auto-register Social User
        User user = userRepository.findByProviderId(providerId)
                .orElseGet(() -> {
                    // Check if a local account already exists with this email
                    return userRepository.findByEmail(email != null ? email : "")
                            .map(existingUser -> {
                                existingUser.setProviderId(providerId);
                                existingUser.setAuthProvider(registrationId.toUpperCase());
                                return userRepository.save(existingUser);
                            })
                            .orElseGet(() -> {
                                // Create brand new Social User
                                User newUser = new User();
                                newUser.setEmail(email);
                                newUser.setFullName(name);
                                newUser.setProviderId(providerId);
                                newUser.setAuthProvider(registrationId.toUpperCase());
                                newUser.setIsActive(true);
                                newUser.setPassword("{noop}social_login_no_password"); // Safe placeholder

                                // FIX: Updated to find "ROLE_CUSTOMER" to match your DB update
                                Role customerRole = roleRepository.findByRoleName("ROLE_CUSTOMER")
                                        .orElseThrow(() -> new RuntimeException("Error: Role ROLE_CUSTOMER not found!"));

                                // Ensure roles set is initialized
                                if (newUser.getRoles() == null) newUser.setRoles(new HashSet<>());
                                newUser.getRoles().add(customerRole);

                                return userRepository.save(newUser);
                            });
                });

        // 2. Map Roles to Authorities (Ensures ROLE_ prefix is present)
        Set<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> {
                    String roleName = role.getRoleName();
                    return new SimpleGrantedAuthority(roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName);
                })
                .collect(Collectors.toSet());

        // 3. Determine identify attribute (email is preferred for Google)
        String userNameAttributeName = oAuth2User.getAttributes().containsKey("email") ? "email" : providerIdKey;

        return new DefaultOAuth2User(
                authorities,
                oAuth2User.getAttributes(),
                userNameAttributeName
        );
    }
}