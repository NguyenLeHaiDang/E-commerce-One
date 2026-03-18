package com.horstore.service;

import com.horstore.entity.Horse;
import java.util.List;

public interface HorseService {

    List<Horse> getAllHorses();

    Horse getHorseById(Long id);

    Horse saveHorse(Horse horse);

    void deleteHorse(Long id);

}