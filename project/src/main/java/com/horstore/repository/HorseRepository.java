package com.horstore.repository;

import com.horstore.entity.Horse;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface HorseRepository extends JpaRepository<Horse, Long> {

    long count();

    List<Horse> findByNameContainingIgnoreCase(String name);

    @Query("""
        SELECT DISTINCT h FROM Horse h
        LEFT JOIN FETCH h.images
    """)
    List<Horse> findAllWithImages();
}