package com.horstore.controller;

import com.horstore.entity.User;
import com.horstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class InquiryController {

    @Autowired
    private UserService userService;

    @GetMapping("/inquiries")
    public String showUserInquiries(Principal principal, Model model) {
        // 1. Security check: Redirect to login if session is expired
        if (principal == null) {
            return "redirect:/login";
        }

        // 2. Fetch user data for the sidebar (Avatar, Name, Email)
        User user = userService.findByEmail(principal.getName());
        model.addAttribute("user", user);

        // 3. Variables for the Header
        model.addAttribute("name", user.getFullName());

        // 4. Return the specific HTML file name
        return "user-inquiries";
    }
}