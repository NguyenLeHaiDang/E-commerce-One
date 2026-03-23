package com.horstore.repository;

import com.horstore.entity.Horse;
import com.horstore.entity.User;
import com.horstore.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    // 1. For the Header/Counter
    @Query("SELECT COUNT(w) FROM Wishlist w WHERE w.user.email = :email")
    int countByUserEmail(@Param("email") String email);

    // 2. For the Marketplace (Highlighting Red Hearts)
    @Query("SELECT w.horse.id FROM Wishlist w WHERE w.user.email = :email")
    Set<Long> findHorseIdsByUserEmail(@Param("email") String email);

    // 3. For the "My Wishlist" Page
    @Query("SELECT w FROM Wishlist w WHERE w.user.email = :email")
    List<Wishlist> findAllByUserEmail(@Param("email") String email);

    // 4. For Toggling (Checking if exists before adding/deleting)
    @Query("SELECT w FROM Wishlist w WHERE w.user.email = :email AND w.horse.id = :horseId")
    Optional<Wishlist> findByEmailAndHorseId(@Param("email") String email, @Param("horseId") Long horseId);

    // 5. For Removing from Wishlist
    @Modifying
    @Transactional
    @Query("DELETE FROM Wishlist w WHERE w.user.email = :email AND w.horse.id = :horseId")
    void deleteByEmailAndHorseId(@Param("email") String email, @Param("horseId") Long horseId);
}