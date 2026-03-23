package com.horstore.controller;

import com.horstore.entity.Horse;
import com.horstore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HorseController {

    @Autowired private HorseRepository horseRepository;
    @Autowired private HorseBreedRepository breedRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private WishlistRepository wishlistRepository;

    @GetMapping("/marketplace")
    public String marketplace(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long breedId,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            Model model,
            Authentication authentication) {

        setupUserContext(model, authentication);

        Pageable pageable = PageRequest.of(page, 9, Sort.by("createdAt").descending());
        Page<Horse> horsePage = horseRepository.searchHorses(keyword, breedId, maxPrice, pageable);

        // Wishlist logic
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            String email = getEmailFromAuth(authentication);

            if (email != null && !email.isEmpty()) {
                // Get a list of horse IDs directly using the email
                java.util.Set<Long> wishlistHorseIds = wishlistRepository.findHorseIdsByUserEmail(email);

                // Mark the horses in the current page results
                horsePage.getContent().forEach(horse -> {
                    if (wishlistHorseIds.contains(horse.getId())) {
                        horse.setInWishlist(true);
                    }
                });
            }
        }

        model.addAttribute("horses", horsePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", horsePage.getTotalPages());
        model.addAttribute("breeds", breedRepository.findAll());
        model.addAttribute("paramKeyword", keyword);
        model.addAttribute("totalItems", horsePage.getTotalElements()); // Add this line
        model.addAttribute("paramBreed", breedId);

        return "marketplace";
    }

    @GetMapping("/horse/{id}")
    public String horseDetail(@PathVariable Long id, Model model, Authentication authentication) {
        setupUserContext(model, authentication);

        Horse horse = horseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Horse not found: " + id));

        model.addAttribute("horse", horse);
        model.addAttribute("images", horse.getImages());

        return "horse-detail";
    }

    private void setupUserContext(Model model, Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String email = getEmailFromAuth(auth);

            userRepository.findByEmail(email).ifPresent(user -> {
                model.addAttribute("name", user.getFullName());
                // FIX: Changed countByUser(user) to countByUserEmail(email)
                model.addAttribute("wishlistCount", wishlistRepository.countByUserEmail(email));
            });
        } else {
            model.addAttribute("wishlistCount", 0);
        }
    }

    private String getEmailFromAuth(Authentication auth) {
        if (auth == null) return null;
        if (auth.getPrincipal() instanceof OAuth2User oauth) {
            return oauth.getAttribute("email");
        } else if (auth.getPrincipal() instanceof UserDetails user) {
            return user.getUsername(); // In Spring Security, 'username' maps to the email field
        }
        return null;
    }
}