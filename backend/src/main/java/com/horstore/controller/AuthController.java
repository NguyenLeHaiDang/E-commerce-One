package com.horstore.controller;

import com.horstore.dto.*;
import com.horstore.entity.User;
import com.horstore.repository.UserRepository;
import com.horstore.service.AuthService;
import com.horstore.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
public class AuthController {
    @Autowired private AuthService authService;
    @Autowired private UserRepository userRepository;
    @Autowired private EmailService emailService;

    @PostMapping("/register")
    public String handleRegister(@ModelAttribute UserRegistrationDto req, Model model) {
        try {
            authService.register(req);
            return "redirect:/login?success";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "login";
        }
    }

    @PostMapping("/forgot-password")
    public String handleForgot(@RequestParam String email, Model model) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            // 1. Generate a random secure token
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            userRepository.save(user);

            // 2. Send the reset email
            String resetLink = "http://localhost:8081/reset-password?token=" + token;
            String subject = "Horstore Elite - Password Reset Request";
            String body = "Dear Customer,\n\n"
                    + "We received a request to reset your password. Please click the link below to set a new one:\n"
                    + resetLink + "\n\n"
                    + "If you did not request this, please ignore this email.\n"
                    + "Best regards,\nThe Horstore Team";

            emailService.sendEmail(email, subject, body);

            model.addAttribute("msg", "A password reset link has been sent to your email address.");
        } else {
            model.addAttribute("error", "We couldn't find an account associated with that email address.");
        }
        return "login";
    }

    // Display the reset password form
    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam String token, Model model) {
        User user = userRepository.findByResetToken(token).orElse(null);
        if (user == null) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "login";
        }
        model.addAttribute("token", token);
        return "reset-password"; // Ensure your file name is reset-password.html
    }

    // Process the new password submission
    @PostMapping("/reset-password")
    public String handleResetPassword(@RequestParam String token,
                                      @RequestParam String newPassword,
                                      Model model) {
        User user = userRepository.findByResetToken(token).orElse(null);
        if (user != null) {
            authService.updatePassword(user.getEmail(), newPassword);
            user.setResetToken(null); // Invalidate token after successful use
            userRepository.save(user);
            model.addAttribute("msg", "Your password has been updated successfully. Please sign in.");
            return "redirect:/login";
        }
        model.addAttribute("error", "The reset token is invalid.");
        return "login";
    }

    @GetMapping("/verify")
    public String verifyAccount(@RequestParam("token") String token, Model model) {
        User user = userRepository.findByVerificationCode(token).orElse(null);

        if (user == null) {
            model.addAttribute("error", "The activation link is invalid or has expired.");
            return "login";
        }

        user.setIsActive(true);
        user.setVerificationCode(null);
        userRepository.save(user);

        model.addAttribute("msg", "Your account is now active! You can access your elite collection.");
        return "login";
    }
}