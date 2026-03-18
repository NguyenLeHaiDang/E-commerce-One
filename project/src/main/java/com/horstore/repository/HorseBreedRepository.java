package com.horstore.repository;

import com.horstore.entity.HorseBreed;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HorseBreedRepository extends JpaRepository<HorseBreed, Integer> {
}