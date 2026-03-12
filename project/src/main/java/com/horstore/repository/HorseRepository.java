package com.horstore.repository;

import com.horstore.entity.Horse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HorseRepository extends JpaRepository<Horse, Long> {

    long count();
    List<Horse> findByNameContainingIgnoreCase(String name);
}