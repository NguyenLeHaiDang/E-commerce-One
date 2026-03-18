package com.horstore.repository;

import com.horstore.entity.Horse;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface HorseRepository extends JpaRepository<Horse, Long> {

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