package com.horstore.service;

import com.horstore.dto.HorseDto;
import com.horstore.dto.HorseImageDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface HorseService {

    List<HorseDto> getAllHorseDtos();

    HorseDto create(HorseDto dto);

    HorseDto update(Long id, HorseDto dto);

    void deleteHorse(Long id);

    HorseImageDto addHorseImage(Long horseId, MultipartFile file);

    void deleteHorseImage(Long imageId);
}