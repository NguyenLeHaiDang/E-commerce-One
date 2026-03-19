package com.horstore.repository;

import com.horstore.entity.Horse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface HorseRepository extends JpaRepository<Horse, Long> {

    // 1. Keep this for cases where you want ALL horses without pagination
    @Query("""
    SELECT DISTINCT h FROM Horse h
    LEFT JOIN FETCH h.images
    LEFT JOIN FETCH h.breed
    LEFT JOIN FETCH h.gender
    LEFT JOIN FETCH h.stable
    LEFT JOIN FETCH h.status
""")
    List<Horse> findAllWithDetails();

    // 2. This is the one used by your new HomeController for the 10-per-page list
    @EntityGraph(attributePaths = {"breed", "gender", "type", "status"})
    @Query("SELECT h FROM Horse h WHERE (:kw IS NULL OR LOWER(h.name) LIKE LOWER(CONCAT('%', :kw, '%'))) " +
            "AND (:bid IS NULL OR h.breed.id = :bid) " +
            "AND (:price IS NULL OR h.price <= :price)")
    Page<Horse> searchHorses(@Param("kw") String keyword,
                             @Param("bid") Long breedId,
                             @Param("price") Double price,
                             Pageable pageable);
    @Query("""
    SELECT DISTINCT h FROM Horse h
    LEFT JOIN FETCH h.images
    LEFT JOIN FETCH h.breed
    LEFT JOIN FETCH h.gender
    LEFT JOIN FETCH h.stable
    LEFT JOIN FETCH h.status
""")
    List<Horse> findAllWithDetails();
}