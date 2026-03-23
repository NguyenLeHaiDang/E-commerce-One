package com.horstore.controller;

import com.horstore.entity.User;
import com.horstore.repository.UserRepository;
import com.horstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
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

    // 1. This displays the account page
    @GetMapping("/account")
    public String showAccountPage(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        // Get user safely through service
        User user = userService.findByEmail(principal.getName());
        model.addAttribute("user", user);

        return "user-details"; // Ensure this matches your HTML file name
    }

    @PostMapping("/account/update")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam String address,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) return "redirect:/login";

        try {
            userService.updateUserProfile(principal.getName(), fullName, phone, address);
            redirectAttributes.addFlashAttribute("profileSuccess", "Settings saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("profileError", "Update failed: " + e.getMessage());
        }

        return "redirect:/account";
    }

    @GetMapping("/profile")
    public String showProfile(Principal principal, Model model) {
        User user = userService.findByEmail(principal.getName());
        model.addAttribute("user", user);
        return "profile";
    }
}