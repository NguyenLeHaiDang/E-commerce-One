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

        // Lấy tên provider (google hoặc facebook)
        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        String providerIdKey = registrationId.equalsIgnoreCase("google") ? "sub" : "id";
        String providerId = oAuth2User.getAttribute(providerIdKey);

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // Nếu providerId vẫn null (trường hợp hy hữu), dừng lại để tránh lỗi query IS NULL
        if (providerId == null) {
            throw new RuntimeException("Could not find Provider ID from " + registrationId);
        }

        // 1. Tìm hoặc tạo mới User dựa trên ProviderID
        User user = userRepository.findByProviderId(providerId)
                .orElseGet(() -> {
                    // Nếu không thấy ID, có thể check thử email xem user đã đăng ký form thường chưa
                    return userRepository.findByEmail(email != null ? email : "")
                            .map(existingUser -> {
                                // Link tài khoản thường với Social ID
                                existingUser.setProviderId(providerId);
                                existingUser.setAuthProvider(registrationId.toUpperCase());
                                return userRepository.save(existingUser);
                            })
                            .orElseGet(() -> {
                                // Tạo user hoàn toàn mới
                                User newUser = new User();
                                newUser.setEmail(email); // Lưu ý: Facebook có thể không trả về email nếu dùng SĐT
                                newUser.setFullName(name);
                                newUser.setProviderId(providerId);
                                newUser.setAuthProvider(registrationId.toUpperCase());
                                newUser.setIsActive(true);
                                newUser.setPassword(""); // Social login không cần pass, nhưng vì password trong db để not null, so

                                Role customerRole = roleRepository.findByRoleName("CUSTOMER")
                                        .orElseThrow(() -> new RuntimeException("Error: Role CUSTOMER not found!"));
                                newUser.getRoles().add(customerRole);
                                return userRepository.save(newUser);
                            });
                });

        // 2. Map Roles sang Authorities
        Set<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> {
                    String roleName = role.getRoleName();
                    if (!roleName.startsWith("ROLE_")) roleName = "ROLE_" + roleName;
                    return new SimpleGrantedAuthority(roleName);
                })
                .collect(Collectors.toSet());

        // 3. Trả về DefaultOAuth2User
        // "email" là attribute name để Spring định danh user (phải tồn tại trong oAuth2User.getAttributes())
        // Nếu Facebook ko có email, bạn có thể dùng "id" hoặc "name"
        String userNameAttributeName = oAuth2User.getAttributes().containsKey("email") ? "email" : providerIdKey;

        return new DefaultOAuth2User(
                authorities,
                oAuth2User.getAttributes(),
                userNameAttributeName
        );
    }
}