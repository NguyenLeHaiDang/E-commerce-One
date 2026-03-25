package com.horstore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class InquiryController {

    @GetMapping("/inquiries")
    public String showUserInquiries(Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        return "user-inquiries";
    }
}