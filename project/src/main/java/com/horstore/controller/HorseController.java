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

    // DRY: Helper to avoid repeating user logic in every method
    private void setupUserContext(Model model, Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String email = "";
            if (auth.getPrincipal() instanceof OAuth2User oauth) email = oauth.getAttribute("email");
            else if (auth.getPrincipal() instanceof UserDetails user) email = user.getUsername();

            userRepository.findByEmail(email).ifPresent(user -> {
                model.addAttribute("name", user.getFullName());
                model.addAttribute("wishlistCount", wishlistRepository.countByUser(user));
            });
        } else {
            model.addAttribute("wishlistCount", 0);
        }
    }
}