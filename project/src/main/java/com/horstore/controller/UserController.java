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

        try {
            User user = userService.findByEmail(principal.getName());
            model.addAttribute("user", user);
            // For header/sidebar
            model.addAttribute("name", user.getFullName());
            model.addAttribute("email", user.getEmail());
            model.addAttribute("wishlistCount", 0);
        } catch (Exception e) {
            model.addAttribute("name", "User");
        }
        return "profile";
    }

    /**
     * 2. VIEW THE EDIT PAGE (The missing piece!)
     * This handles the GET request when you click "Update Legacy Profile".
     */
    @GetMapping("/profile/user-details")
    public String showUserDetailsForm(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        User user = userService.findByEmail(principal.getName());
        model.addAttribute("user", user);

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
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) return "redirect:/login";

        try {
            // Update DB
            userService.updateUserProfile(principal.getName(), fullName, phone, address);

            // Optional: Refresh Security Context if display the name in the header
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                    principal.getName(),
                    auth.getCredentials(),
                    auth.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(newAuth);

            redirectAttributes.addFlashAttribute("profileSuccess", "Legacy Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("profileError", "Update failed: " + e.getMessage());
            return "redirect:/profile/user-details"; // Stay on edit page if it fails
        }

        // Redirect back to the main dashboard after success
        return "redirect:/profile";
    }
}