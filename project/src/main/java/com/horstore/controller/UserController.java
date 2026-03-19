package com.horstore.controller;

import com.horstore.entity.User;
import com.horstore.repository.UserRepository;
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
    private UserRepository userRepository;

    // 1. ADD THIS: This displays the account page
    @GetMapping("/account")
    public String showAccountPage(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }

        // Fetch the user and add to model so th:object="${user}" works
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        return "user-details"; // Matches account.html
    }

    // 2. UPDATE THIS: Changed path to match your HTML form action
    @PostMapping("/account/update")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam String address,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(principal.getName()).orElse(null);

        if (user != null) {
            user.setFullName(fullName);
            user.setPhone(phone);
            user.setAddress(address);
            userRepository.save(user);

            // Redirect back to the account page with a success message
            redirectAttributes.addFlashAttribute("profileSuccess", "Settings saved successfully!");
        }

        return "redirect:/account";
    }
}