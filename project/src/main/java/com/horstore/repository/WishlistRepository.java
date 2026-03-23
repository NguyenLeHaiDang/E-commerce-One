package com.horstore.repository;

import com.horstore.entity.Horse;
import com.horstore.entity.User;
import com.horstore.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByUser(User user);
    long countByUser(User user);
    Optional<Wishlist> findByUserAndHorse(User user, Horse horse);
    void deleteByUserAndHorse(User user, Horse horse);
}