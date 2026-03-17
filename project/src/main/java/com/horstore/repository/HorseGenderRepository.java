package com.horstore.repository;

import com.horstore.entity.HorseGender;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HorseGenderRepository extends JpaRepository<HorseGender, Integer> {
}