package com.horstore.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InquiryDto {
    private Long id;
    private String customerName; // Tương ứng với full_name
    private String email;
    private String message;
    private String status;
    private LocalDateTime createdAt;
}