package com.horstore.repository;

import com.horstore.entity.HorseType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HorseTypeRepository extends JpaRepository<HorseType, Integer> {
}
