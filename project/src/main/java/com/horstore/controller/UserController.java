package com.horstore.controller;

import com.horstore.entity.User;
import com.horstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam String address,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        // principal.getName() returns the email (username) in Spring Security
        User user = userRepository.findByEmail(principal.getName()).orElse(null);

        if (user != null) {
            user.setFullName(fullName);
            user.setPhone(phone);
            user.setAddress(address);

            userRepository.save(user);

            // This message will be available in index.html after redirect
            redirectAttributes.addFlashAttribute("profileSuccess", "Your elite profile has been updated.");
        }

        return "redirect:/home";
    }
}