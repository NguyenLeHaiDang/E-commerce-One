package com.horstore.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HorseDto {

    private Long id;

    private String name;

    // Sửa Long -> Integer để khớp với bảng Horse_Breeds (INT)
    private Integer breedId;
    private String breedName;

    // Sửa Long -> Integer để khớp với bảng Horse_Genders (INT)
    private Integer genderId;
    private String genderName;

    private Integer age;

    private Double height;

    private String color;

    // stableId giữ nguyên Long vì bảng Stables dùng BIGINT
    private Long stableId;
    private String stableName;
    private String stableLocation;

    private BigDecimal price;

    // Thêm statusId để backend nhận dữ liệu từ Frontend khi lưu mới/cập nhật
    private Integer statusId;
    private String status;

    private String description;

    private String imageUrl;

    private Integer disciplineId;
    private String disciplineName;

    private Integer typeId;
    private String typeName;

    // Thêm thuộc tính này vào dưới cùng của HorseDto.java
    private java.util.List<HorseImageDto> gallery;
}