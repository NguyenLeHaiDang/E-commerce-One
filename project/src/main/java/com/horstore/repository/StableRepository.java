package com.horstore.repository;

import com.horstore.entity.Stable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StableRepository extends JpaRepository<Stable, Long> {
}