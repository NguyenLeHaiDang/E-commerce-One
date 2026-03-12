package com.horstore.service;

import com.horstore.entity.Horse;
import com.horstore.repository.HorseRepository;
import com.horstore.service.HorseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HorseServiceImpl implements HorseService {

    private final HorseRepository horseRepository;

    @Override
    public List<Horse> getAllHorses() {
        return horseRepository.findAllWithImages();
    }

    @Override
    public Horse getHorseById(Long id) {
        return horseRepository.findById(id).orElse(null);
    }

    @Override
    public Horse saveHorse(Horse horse) {
        return horseRepository.save(horse);
    }

    @Override
    public void deleteHorse(Long id) {
        horseRepository.deleteById(id);
    }
}