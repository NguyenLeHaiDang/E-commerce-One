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

    @Autowired private WishlistRepository wishlistRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private HorseRepository horseRepository;

    @Override
    @Transactional
    public boolean toggleWishlist(String email, Long horseId) {
        // 1. Check if the entry already exists using the Email + ID method
        Optional<Wishlist> existing = wishlistRepository.findByEmailAndHorseId(email, horseId);

        if (existing.isPresent()) {
            // 2. If it exists, remove it directly using the ID method
            wishlistRepository.deleteByEmailAndHorseId(email, horseId);
            return false; // Removed
        } else {
            // 3. ONLY if we need to CREATE, do we fetch the full User and Horse objects
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Horse horse = horseRepository.findById(horseId)
                    .orElseThrow(() -> new RuntimeException("Horse not found"));

            Wishlist wishlist = new Wishlist();
            wishlist.setUser(user);
            wishlist.setHorse(horse);
            wishlist.setCreatedAt(LocalDateTime.now());
            wishlistRepository.save(wishlist);
            return true; // Added
        }
    }

    @Override
    public List<Horse> getHorsesInWishlist(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // FIX: Call the new email method and pass user.getEmail()
        return wishlistRepository.findAllByUserEmail(user.getEmail()).stream()
                .map(Wishlist::getHorse)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isHorseInWishlist(String email, Long horseId) {
        return wishlistRepository.findByEmailAndHorseId(email, horseId).isPresent();
    }
}