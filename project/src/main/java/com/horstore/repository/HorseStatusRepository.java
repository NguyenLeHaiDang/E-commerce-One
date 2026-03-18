package com.horstore.repository;

import com.horstore.entity.HorseStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HorseStatusRepository extends JpaRepository<HorseStatus, Integer> {
}
