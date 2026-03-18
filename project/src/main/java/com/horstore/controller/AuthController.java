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
import jakarta.servlet.http.HttpSession;
import java.util.Random;
import java.util.UUID;

@Controller
public class AuthController {
    @Autowired private AuthService authService;
    @Autowired private UserRepository userRepository;
    @Autowired private EmailService emailService;

    // Fast Check API for Frontend
    @GetMapping("/api/auth/check-email")
    @ResponseBody
    public boolean checkEmailExists(@RequestParam String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    @PostMapping("/register")
    public String handleRegister(@ModelAttribute UserRegistrationDto req, HttpSession session, Model model) {
        try {
            // 1. Generate 6-digit code
            String otpCode = String.format("%06d", new Random().nextInt(999999));

            // 2. Store data and code in Session (not DB yet)
            session.setAttribute("pendingUser", req);
            session.setAttribute("otpCode", otpCode);

            // 3. Send the OTP Email
            String subject = "Your Horstore Verification Code";
            String body = "Your verification code is: " + otpCode;
            emailService.sendEmail(req.getEmail(), subject, body);

            // 4. Show the OTP input field (via a fragment or new page)
            model.addAttribute("showOtpModal", true);
            return "login";
        } catch (Exception e) {
            model.addAttribute("regError", e.getMessage());
            model.addAttribute("showReg", true);
            return "login";
        }
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String userOtp, HttpSession session, Model model) {
        String sessionOtp = (String) session.getAttribute("otpCode");
        UserRegistrationDto pendingUser = (UserRegistrationDto) session.getAttribute("pendingUser");

        if (sessionOtp != null && sessionOtp.equals(userOtp)) {
            // OTP matches! Now save to database
            authService.register(pendingUser);

            // Clear session
            session.removeAttribute("otpCode");
            session.removeAttribute("pendingUser");

            return "redirect:/login?success";
        } else {
            model.addAttribute("otpError", "Invalid verification code. Please try again.");
            model.addAttribute("showOtpModal", true);
            return "login";
        }
    }

    @PostMapping("/forgot-password")
    public String handleForgot(@RequestParam String email, Model model) {
        // Check if the user exists in the horse_v2 database
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            // 1. Generate a random secure token
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            userRepository.save(user);

            // 2. Prepare the reset link
            String resetLink = "http://localhost:8081/reset-password?token=" + token;
            String subject = "Horstore Elite - Password Reset Request";
            String body = "Dear " + user.getFullName() + ",\n\n"
                    + "We received a request to reset your password. Please click the link below to set a new one:\n"
                    + resetLink + "\n\n"
                    + "If you did not request this, please ignore this email.\n"
                    + "Best regards,\nThe Horstore Team";

            // 3. Send the email
            emailService.sendEmail(email, subject, body);

            // Success message for the UI
            model.addAttribute("msg", "A password reset link has been sent to your email address.");
            model.addAttribute("showForgot", true); // KEEP MODAL OPEN TO SHOW ERROR
        } else {
            // ERROR: This triggers the "Email Not Found" message in the UI
            model.addAttribute("error", "We couldn't find an account associated with that email address.");
            model.addAttribute("showForgot", true); // KEEP MODAL OPEN TO SHOW ERROR
        }

        // Return to login page to show the alert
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

            // Use redirect with a parameter so the HTML can detect it
            return "redirect:/login?resetSuccess";
        }

        // If token is invalid, we stay on login and show the error via model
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