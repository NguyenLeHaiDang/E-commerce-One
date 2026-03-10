package com.horstore.controller;

import com.horstore.dto.*;
import com.horstore.entity.User;
import com.horstore.repository.UserRepository;
import com.horstore.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    @Autowired private AuthService authService;
    @Autowired private UserRepository userRepository;

    // REMOVED handleLogin: Spring Security handles POST /login automatically!

    @PostMapping("/register")
    public String handleRegister(@ModelAttribute UserRegistrationDto req, Model model) {
        try {
            authService.register(req);
            return "redirect:/login?success";
        } catch (Exception e) {
            model.addAttribute("error", "Đăng ký thất bại: " + e.getMessage());
            return "login";
        }
    }

    @PostMapping("/forgot-password")
    public String handleForgot(@RequestParam String email, Model model) {
        if (userRepository.findByEmail(email).isPresent()) {
            authService.updatePassword(email, "123456");
            model.addAttribute("msg", "Mật khẩu đã được reset về '123456'. Hãy đăng nhập và đổi lại ngay!");
        } else {
            model.addAttribute("error", "Email không tồn tại trong hệ thống!");
        }
        return "login";
    }

    @PostMapping("/change-password")
    public String handleChangePassword(@RequestParam String email,
                                       @RequestParam String oldPassword,
                                       @RequestParam String newPassword,
                                       Model model) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null && authService.checkPassword(oldPassword, user.getPassword())) {
            authService.updatePassword(email, newPassword);
            model.addAttribute("msg", "Đổi mật khẩu thành công!");
            return "redirect:/home";
        }
        model.addAttribute("error", "Mật khẩu cũ không chính xác!");
        return "change-password-page";
    }
}