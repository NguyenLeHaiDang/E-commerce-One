package com.horstore.repository;

import com.horstore.entity.HorseImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HorseImageRepository extends JpaRepository<HorseImage, Long> {

}