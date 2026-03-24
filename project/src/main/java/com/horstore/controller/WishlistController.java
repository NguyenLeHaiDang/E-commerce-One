package com.horstore.controller;

import org.springframework.ui.Model;
import com.horstore.entity.Horse;
import com.horstore.entity.User;
import com.horstore.service.UserService;
import com.horstore.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private UserService userService;

    // 1. Show the Wishlist Page
    @GetMapping
    public String showWishlist(Principal principal, Model model) {
        // Guard clause: If not logged in, go to login
        if (principal == null) return "redirect:/login";

        // Fetch User Data
        User user = userService.findByEmail(principal.getName());

        // Fetch horses in user's wishlist
        List<Horse> wishlistHorses = wishlistService.getHorsesInWishlist(user.getUserId());

        // --- MODEL ATTRIBUTES FOR WISHLIST CONTENT ---
        model.addAttribute("wishlistItems", wishlistHorses);
        model.addAttribute("user", user);

        // --- MANDATORY ATTRIBUTES FOR HEADER.HTML ---
        model.addAttribute("name", user.getFullName());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("wishlistCount", wishlistHorses.size());

        return "wishlist";
    }

    // 2. Handle "Remove from Wishlist" (Redirect version)
    @PostMapping("/remove/{id}")
    public String removeFromWishlist(@PathVariable Integer id, Principal principal) {
        if (principal != null) {
            wishlistService.toggleWishlist(principal.getName(), id.longValue());
        }
        return "redirect:/wishlist";
    }

    // 3. Optional: API for "Heart" button toggles on Marketplace
    @PostMapping("/toggle/{horseId}")
    @ResponseBody
    public ResponseEntity<?> toggleWishlist(@PathVariable Long horseId, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login required");
        }
        boolean isAdded = wishlistService.toggleWishlist(principal.getName(), horseId);
        return ResponseEntity.ok(isAdded);
    }
}

