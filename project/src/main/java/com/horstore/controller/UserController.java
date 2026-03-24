package com.horstore.controller;

import com.horstore.entity.User;
import com.horstore.repository.UserRepository;
import com.horstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public String showProfile(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        try {
            User user = userService.findByEmail(principal.getName());
            model.addAttribute("user", user);
            model.addAttribute("name", user.getFullName());
            model.addAttribute("email", user.getEmail());
            model.addAttribute("wishlistCount", 0); // Placeholder
        } catch (Exception e) {
            // Fallback data so the header doesn't crash
            model.addAttribute("name", "User");
            model.addAttribute("wishlistCount", 0);
        }

        return "profile";
    }

    @PostMapping("/profile/user-details")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam String address,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) return "redirect:/login";

        try {
            // 1. Save to Database
            userService.updateUserProfile(principal.getName(), fullName, phone, address);

            // 2. Refresh the Spring Security Session (The "Magic" part)
            User updatedUser = userService.findByEmail(principal.getName());
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            // This creates a new token with the updated user details
            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                    principal.getName(), // current email/username
                    auth.getCredentials(),
                    auth.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(newAuth);

            redirectAttributes.addFlashAttribute("profileSuccess", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("profileError", "Update failed: " + e.getMessage());
        }

        return "redirect:/profile";
    }
}