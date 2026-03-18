package com.horstore.repository;

import com.horstore.entity.User;
import com.horstore.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    long countByUser(User user);

    // Bonus: Check if a specific horse is already wishlisted
    boolean existsByUserAndHorseId(User user, Long horseId);
}