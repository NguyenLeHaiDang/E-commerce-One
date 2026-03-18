package com.horstore.controller;

import com.horstore.entity.User;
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
public class HomeController {

    @Autowired private HorseRepository horseRepository;
    @Autowired private HorseBreedRepository breedRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private WishlistRepository wishlistRepository;

    @GetMapping({"/", "/home", "/index"})
    public String home(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long breedId,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            Model model,
            Authentication authentication) {

        // 1. AUTHENTICATION & USER CONTEXT
        if (isUserLoggedIn(authentication)) {

            String email = getEmailFromAuthentication(authentication);
            userRepository.findByEmail(email).ifPresent(user -> {
                model.addAttribute("user", user);
                model.addAttribute("name", user.getFullName());
                model.addAttribute("email", user.getEmail());
                model.addAttribute("phone", user.getPhone());
                model.addAttribute("address", user.getAddress());
                model.addAttribute("wishlistCount", wishlistRepository.countByUser(user));
            });
            model.addAttribute("photo", getPhotoUrl(authentication));
        } else {
            model.addAttribute("wishlistCount", 0);
        }

        // 2. PAGINATED DATA FETCHING
        Pageable pageable = PageRequest.of(page, 6, Sort.by("createdAt").descending());
        Page<Horse> horsePage = horseRepository.searchHorses(keyword, breedId, maxPrice, pageable);

        // 3. MODEL ATTRIBUTES FOR UI
        model.addAttribute("horsePage", horsePage);
        model.addAttribute("horses", horsePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", horsePage.getTotalPages());
        model.addAttribute("totalItems", horsePage.getTotalElements());

        // --- ANCHOR LOGIC ---
        // This ensures that when a user clicks pagination, they stay at the marketplace
        model.addAttribute("anchor", "#marketplace");

        // UI State Preservation
        model.addAttribute("breeds", breedRepository.findAll());
        model.addAttribute("paramKeyword", keyword);
        model.addAttribute("paramBreed", breedId);
        model.addAttribute("paramMaxPrice", maxPrice);

        return "index"; // Change to "home" if your file is home.html
    }

    @GetMapping("/marketplace")
    public String marketplace(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long breedId,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            Model model,
            Authentication authentication) {

        if (isUserLoggedIn(authentication)) {
            if (hasRole(authentication, "ROLE_ADMIN")) {
                return "redirect:/admin/dashboard";
            }

            String email = getEmailFromAuthentication(authentication);
            userRepository.findByEmail(email).ifPresent(user -> {
                model.addAttribute("user", user);
                model.addAttribute("name", user.getFullName());
                model.addAttribute("email", user.getEmail());
                model.addAttribute("phone", user.getPhone());
                model.addAttribute("address", user.getAddress());
                model.addAttribute("wishlistCount", wishlistRepository.countByUser(user));
            });
            model.addAttribute("photo", getPhotoUrl(authentication));
        } else {
            model.addAttribute("wishlistCount", 0);
        }

        Pageable pageable = PageRequest.of(page, 9, Sort.by("createdAt").descending());
        Page<Horse> horsePage = horseRepository.searchHorses(keyword, breedId, maxPrice, pageable);

        model.addAttribute("horsePage", horsePage);
        model.addAttribute("horses", horsePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", horsePage.getTotalPages());
        model.addAttribute("totalItems", horsePage.getTotalElements());

        model.addAttribute("breeds", breedRepository.findAll());
        model.addAttribute("paramKeyword", keyword);
        model.addAttribute("paramBreed", breedId);
        model.addAttribute("paramMaxPrice", maxPrice);
        model.addAttribute("anchor", "");

        return "marketplace";
    }

    @GetMapping("/horse/{id}")
    public String horseDetail(@PathVariable Long id,
                              Model model,
                              Authentication authentication) {

        if (isUserLoggedIn(authentication)) {
            if (hasRole(authentication, "ROLE_ADMIN")) {
                return "redirect:/admin/dashboard";
            }

            String email = getEmailFromAuthentication(authentication);
            userRepository.findByEmail(email).ifPresent(user -> {
                model.addAttribute("user", user);
                model.addAttribute("name", user.getFullName());
                model.addAttribute("email", user.getEmail());
                model.addAttribute("phone", user.getPhone());
                model.addAttribute("address", user.getAddress());
                model.addAttribute("wishlistCount", wishlistRepository.countByUser(user));
            });
            model.addAttribute("photo", getPhotoUrl(authentication));
        } else {
            model.addAttribute("wishlistCount", 0);
        }

        Horse horse = horseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Horse not found with id: " + id));

        model.addAttribute("horse", horse);
        model.addAttribute("images", horse.getImages());

        return "horse-detail";
    }

    // --- HELPER METHODS ---

    private boolean isUserLoggedIn(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role));
    }

    private String getEmailFromAuthentication(Authentication auth) {
        if (auth.getPrincipal() instanceof OAuth2User oauth) {
            return oauth.getAttribute("email");
        } else if (auth.getPrincipal() instanceof UserDetails user) {
            return user.getUsername();
        }
        return "";
    }

    private String getPhotoUrl(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof OAuth2User oauth) {
            Object pic = oauth.getAttribute("picture"); // Google
            if (pic == null) pic = oauth.getAttribute("avatar_url"); // GitHub
            return pic != null ? pic.toString() : "";
        }
        return "";
    }
}