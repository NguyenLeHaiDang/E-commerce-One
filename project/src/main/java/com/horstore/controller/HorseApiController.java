package com.horstore.controller;

import com.horstore.dto.HorseDto;
import com.horstore.dto.HorseImageDto;
import com.horstore.service.HorseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/horses")
@RequiredArgsConstructor
public class HorseApiController {

    private final HorseService horseService;

    @GetMapping
    public List<HorseDto> getAllHorseDtos() {
        return horseService.getAllHorseDtos();
    }

    @PostMapping
    public HorseDto create(@RequestBody HorseDto dto) {
        return horseService.create(dto);
    }

    @PutMapping("/{id}")
    public HorseDto update(@PathVariable Long id, @RequestBody HorseDto dto) {
        return horseService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        horseService.deleteHorse(id);
    }

    @PostMapping("/{id}/images")
    public HorseImageDto addImage(@PathVariable Long id, @RequestParam("imageFile") org.springframework.web.multipart.MultipartFile file) {
        return horseService.addHorseImage(id, file);
    }

    @DeleteMapping("/images/{imageId}")
    public void deleteImage(@PathVariable Long imageId) {
        horseService.deleteHorseImage(imageId);
    }

}