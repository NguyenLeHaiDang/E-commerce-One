package com.horstore.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        // We don't need to manually check isAdmin here because
        // SecurityConfig .requestMatchers("/admin/**").hasRole("ADMIN") handles it!

        String username = authentication.getName();
        model.addAttribute("adminEmail", username);

        String initials = (username != null && username.length() >= 2)
                ? username.substring(0, 2).toUpperCase()
                : "AD";
        model.addAttribute("initials", initials);

        // Ensure this file exists at: src/main/resources/templates/admin-dashboard.html
        return "admin-dashboard";
    }

    @GetMapping("/horses")
    public String manageHorses(Model model) {
        // In the future, fetch from horseService.findAll()
        return "horse-manage";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        // In the future, fetch from userService.findAll()
        return "user-manage";
    }
}