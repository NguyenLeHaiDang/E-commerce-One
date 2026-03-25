package com.horstore.controller;

import com.horstore.entity.User;
import com.horstore.service.UserService;
import com.horstore.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private UserService userService;

    @Autowired
    private WishlistService wishlistService;

    @ModelAttribute
    public void addAttributes(Principal principal, Model model) {
        if (principal != null) {
            User user = userService.findByEmail(principal.getName());
            if (user != null) {
                // These are for the Header
                model.addAttribute("name", user.getFullName());
                model.addAttribute("email", user.getEmail());
                //model.addAttribute("photo", user.getPhoto()); // If add photo

                // This is for the Sidebar
                model.addAttribute("user", user);

                // This is for the Wishlist icon
                int count = wishlistService.getHorsesInWishlist(user.getUserId()).size();
                model.addAttribute("wishlistCount", count);
            }
        }
    }
}