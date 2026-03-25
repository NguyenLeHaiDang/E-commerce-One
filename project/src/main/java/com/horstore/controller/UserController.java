package com.horstore.controller;

import com.horstore.entity.User;
import com.horstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 1. MAIN DASHBOARD
     * Shows the high-level profile overview.
     */
    @GetMapping("/profile")
    public String showProfile(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        return "profile";
    }

    /**
     * 2. VIEW THE EDIT PAGE (The missing piece!)
     * This handles the GET request when you click "Update Legacy Profile".
     */
    @GetMapping("/profile/user-details")
    public String showUserDetailsForm(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        return "user-details";
    }

    /**
     * 3. PROCESS THE UPDATE
     * This handles the POST request when the user clicks "Save" inside the form.
     */
    @PostMapping("/profile/user-details")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam String address,
            @RequestParam(required = false) String newPassword,
            @RequestParam(required = false) String confirmPassword,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) return "redirect:/login";
        String email = principal.getName();

        try {
            // Logic for updating profile
            userService.updateUserProfile(email, fullName, phone, address);

            // Logic for updating password
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                if (!newPassword.equals(confirmPassword)) {
                    redirectAttributes.addFlashAttribute("profileError", "Passwords do not match!");
                    return "redirect:/profile/user-details";
                }
                userService.updateUserPassword(email, newPassword);
            }

            redirectAttributes.addFlashAttribute("profileSuccess", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("profileError", "Update failed: " + e.getMessage());
            return "redirect:/profile/user-details";
        }

        return "redirect:/profile";
    }

    @GetMapping("/inquiries")
    public String showUserInquiries(Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        return "user-inquiries";
    }
}