package com.horstore.dto;


import lombok.Data;
import java.math.BigDecimal;

@Data
public class HorseDto {

    private Long id;

    private String name;

    private Long breedId;
    private String breedName;

    private Long genderId;
    private String genderName;

    private Integer age;

    private Double height;

    private String color;

    private Long stableId;
    private String stableName;

    private BigDecimal price;

    private String status;

    private String imageUrl;

    private String description;
}

