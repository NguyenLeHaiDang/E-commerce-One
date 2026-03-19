package com.horstore.dto;

import lombok.Data;

@Data
public class UserDto {
    private Integer id;
    private String fullName;
    private String email;
    private String phone;
    private String password; // Chỉ dùng khi tạo mới hoặc update pass
    private Boolean isActive;
    private String role; // Ví dụ: "ROLE_ADMIN" hoặc "ROLE_CUSTOMER"
}