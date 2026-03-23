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
        if (principal == null) return "redirect:/login";

        String email = principal.getName();
        User user = userService.findByEmail(email);

        // Fetch horses in user's wishlist
        List<Horse> wishlistHorses = wishlistService.getHorsesInWishlist(user.getUserId());

        model.addAttribute("wishlistItems", wishlistHorses);
        model.addAttribute("user", user);

        return "wishlist";
    }

    // 2. Handle "Remove from Wishlist"
    @PostMapping("/remove/{id}")
    public String removeFromWishlist(@PathVariable Long id, Principal principal) {
        if (principal != null) {
            wishlistService.toggleWishlist(principal.getName(), id);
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

