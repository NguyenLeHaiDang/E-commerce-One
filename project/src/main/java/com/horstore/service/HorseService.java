package com.horstore.service;

import com.horstore.dto.HorseDto;
import java.util.List;

public interface HorseService {

    List<HorseDto> getAllHorseDtos();

    HorseDto create(HorseDto dto);

    HorseDto update(Long id, HorseDto dto);

    void deleteHorse(Long id);

}