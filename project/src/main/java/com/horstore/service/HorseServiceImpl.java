package com.horstore.service;

import com.horstore.dto.HorseDto;
import com.horstore.entity.*;
import com.horstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HorseServiceImpl implements HorseService {

    private final HorseTypeRepository typeRepository;
    private final HorseDisciplineRepository disciplineRepository;
    private final HorseRepository horseRepository;
    private final HorseImageRepository horseImageRepository;

    // Inject thêm các Repository để map dữ liệu từ các Dropdown (Khóa ngoại)
    private final HorseBreedRepository breedRepository;
    private final HorseGenderRepository genderRepository;
    private final StableRepository stableRepository;
    private final HorseStatusRepository statusRepository;

    @Override
    public List<HorseDto> getAllHorseDtos() {
        return horseRepository.findAllWithDetails()
                .stream()
                .distinct() // Lọc trùng lặp an toàn ở tầng Java
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public HorseDto create(HorseDto dto) {
        Horse horse = new Horse();
        updateHorseBasicInfo(horse, dto);
        updateHorseRelationships(horse, dto);

        horse.setCreatedAt(java.time.LocalDateTime.now());
        Horse savedHorse = horseRepository.save(horse);

        // XỬ LÝ LƯU ẢNH DẠNG URL
        if (dto.getImageUrl() != null && !dto.getImageUrl().trim().isEmpty()) {
            HorseImage image = new HorseImage();
            image.setImageUrl(dto.getImageUrl()); // Lưu thẳng chuỗi URL
            image.setHorse(savedHorse);
            horseImageRepository.save(image);
        }

        return mapToDto(savedHorse);
    }

    @Override
    public HorseDto update(Long id, HorseDto dto) {
        Horse horse = horseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Horse not found"));

        updateHorseBasicInfo(horse, dto);
        updateHorseRelationships(horse, dto);

        Horse savedHorse = horseRepository.save(horse);

        // CẬP NHẬT ẢNH DẠNG URL
        if (dto.getImageUrl() != null && !dto.getImageUrl().trim().isEmpty()) {
            List<HorseImage> images = horse.getImages();
            if (images != null && !images.isEmpty()) {
                // Đã có ảnh -> Cập nhật URL mới
                HorseImage existingImage = images.get(0);
                existingImage.setImageUrl(dto.getImageUrl());
                horseImageRepository.save(existingImage);
            } else {
                // Chưa có ảnh -> Tạo mới
                HorseImage newImage = new HorseImage();
                newImage.setImageUrl(dto.getImageUrl());
                newImage.setHorse(savedHorse);
                horseImageRepository.save(newImage);
            }
        }

        return mapToDto(savedHorse);
    }

    @Override
    public void deleteHorse(Long id) {
        if (!horseRepository.existsById(id)) {
            throw new RuntimeException("Horse not found");
        }
        horseRepository.deleteById(id);
    }

    // ================== HÀM HỖ TRỢ ==================

    private void updateHorseBasicInfo(Horse horse, HorseDto dto) {
        horse.setName(dto.getName());
        horse.setColor(dto.getColor());
        horse.setPrice(dto.getPrice());
        horse.setHeight(dto.getHeight());
        horse.setAge(dto.getAge());
        horse.setDescription(dto.getDescription());
    }

    private void updateHorseRelationships(Horse horse, HorseDto dto) {
        if (dto.getBreedId() != null) {
            breedRepository.findById(dto.getBreedId()).ifPresent(horse::setBreed);
        }
        if (dto.getGenderId() != null) {
            genderRepository.findById(dto.getGenderId()).ifPresent(horse::setGender);
        }
        if (dto.getStableId() != null) {
            stableRepository.findById(dto.getStableId()).ifPresent(horse::setStable);
        }
        if (dto.getStatusId() != null) {
            statusRepository.findById(dto.getStatusId()).ifPresent(horse::setStatus);
        }
        if (dto.getTypeId() != null) {
            typeRepository.findById(dto.getTypeId()).ifPresent(horse::setType);
        }
        if (dto.getDisciplineId() != null) {
            disciplineRepository.findById(dto.getDisciplineId()).ifPresent(horse::setDiscipline);
        }
    }

    // ================== MAPPER ==================

    private HorseDto mapToDto(Horse horse) {
        HorseDto dto = new HorseDto();

        dto.setId(horse.getId());
        dto.setName(horse.getName());
        dto.setColor(horse.getColor());
        dto.setPrice(horse.getPrice());
        dto.setHeight(horse.getHeight());
        dto.setAge(horse.getAge());
        dto.setDescription(horse.getDescription());

        // Ánh xạ cả ID (để load form Edit) và Name (để hiển thị bảng)
        if (horse.getBreed() != null) {
            dto.setBreedId(horse.getBreed().getId());
            dto.setBreedName(horse.getBreed().getName());
        }

        if (horse.getGender() != null) {
            dto.setGenderId(horse.getGender().getId());
            dto.setGenderName(horse.getGender().getName());
        }

        if (horse.getStatus() != null) {
            dto.setStatusId(horse.getStatus().getId());
            dto.setStatus(horse.getStatus().getName());
        }

        // Gộp khối xử lý Stable
        if (horse.getStable() != null) {
            dto.setStableId(horse.getStable().getId());
            dto.setStableName(horse.getStable().getName());
            dto.setStableLocation(horse.getStable().getLocation());
        }

        if (horse.getImages() != null && !horse.getImages().isEmpty()) {
            dto.setImageUrl(horse.getImages().get(0).getImageUrl());
        }

        if (horse.getType() != null) {
            dto.setTypeId(horse.getType().getId());
            dto.setTypeName(horse.getType().getName());
        }
        if (horse.getDiscipline() != null) {
            dto.setDisciplineId(horse.getDiscipline().getId());
            dto.setDisciplineName(horse.getDiscipline().getName());
        }

        return dto;
    }
}