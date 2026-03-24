package com.horstore.controller;

import com.horstore.entity.Horse;
import com.horstore.entity.User;
import com.horstore.service.UserService;
import com.horstore.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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

        // Fetch the specific wishlist items for the BODY
        User user = userService.findByEmail(principal.getName());
        List<Horse> wishlistHorses = wishlistService.getHorsesInWishlist(user.getUserId());

        // Add data needed for the wishlist BODY (content)
        model.addAttribute("wishlistItems", wishlistHorses);

        return "wishlist";
    }

    // 2. Handle "Remove"
    @PostMapping("/remove/{id}")
    public String removeFromWishlist(@PathVariable Integer id, Principal principal) {
        if (principal != null) {
            wishlistService.toggleWishlist(principal.getName(), id.longValue());
        }
        return "redirect:/wishlist";
    }

    // 3. API Toggle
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