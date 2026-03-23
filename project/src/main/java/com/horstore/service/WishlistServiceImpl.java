package com.horstore.service;

import com.horstore.entity.Horse;
import com.horstore.entity.User;
import com.horstore.entity.Wishlist;
import com.horstore.repository.HorseRepository;
import com.horstore.repository.UserRepository;
import com.horstore.repository.WishlistRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WishlistServiceImpl implements WishlistService {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HorseRepository horseRepository;

    @Override
    @Transactional
    public boolean toggleWishlist(String email, Long horseId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Horse horse = horseRepository.findById(horseId)
                .orElseThrow(() -> new RuntimeException("Horse not found"));

        Optional<Wishlist> existing = wishlistRepository.findByUserAndHorse(user, horse);

        if (existing.isPresent()) {
            wishlistRepository.deleteByUserAndHorse(user, horse);
            return false; // Removed
        } else {
            Wishlist wishlist = new Wishlist();
            wishlist.setUser(user);
            wishlist.setHorse(horse);
            wishlist.setCreatedAt(LocalDateTime.now());
            wishlistRepository.save(wishlist);
            return true; // Added
        }
    }

    @Override
    // FIX 2: Changed Long to Integer to match your User entity
    public List<Horse> getHorsesInWishlist(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return wishlistRepository.findByUser(user).stream()
                .map(Wishlist::getHorse)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isHorseInWishlist(String email, Long horseId) {
        // FIX 3: Safely handle Optional returning null if not found
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return false;

        Horse horse = horseRepository.findById(horseId).orElse(null);
        return horse != null && wishlistRepository.findByUserAndHorse(user, horse).isPresent();
    }
}