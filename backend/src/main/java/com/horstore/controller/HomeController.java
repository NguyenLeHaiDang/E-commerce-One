package com.horstore.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/home", "/index"})
    public String home(Model model, Authentication authentication) {

        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            // 1. Filter Admin Role: Redirect if they shouldn't be here
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                return "redirect:/admin/dashboard";
            }

            // 2. Safely extract User Data
            String name = "Guest";
            String email = "";
            String photo = "";

            Object principal = authentication.getPrincipal();

            if (principal instanceof OAuth2User oauth2User) {
                // Use default if attribute is missing to avoid "null" string
                name = oauth2User.getAttribute("name") != null ?
                        oauth2User.getAttribute("name").toString() : "Google User";
                email = oauth2User.getAttribute("email") != null ?
                        oauth2User.getAttribute("email").toString() : "";

                Object pic = oauth2User.getAttribute("picture");
                photo = (pic != null) ? pic.toString() : "";

            } else if (principal instanceof UserDetails userDetails) {
                name = userDetails.getUsername();
                email = userDetails.getUsername();
            }

            model.addAttribute("name", name);
            model.addAttribute("email", email);
            model.addAttribute("photo", photo);
        }

        return "index";
    }
}