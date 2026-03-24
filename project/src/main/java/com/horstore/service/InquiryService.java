package com.horstore.service;

import com.horstore.dto.InquiryDto;
import com.horstore.entity.Inquiry;
import com.horstore.repository.InquiryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class InquiryService {

    private final InquiryRepository inquiryRepository;

    // Hàm nhận dữ liệu từ Form trang chủ của khách
    public InquiryDto createInquiry(InquiryDto dto) {
        Inquiry inquiry = new Inquiry();
        inquiry.setFullName(dto.getCustomerName());
        inquiry.setEmail(dto.getEmail());
        inquiry.setMessage(dto.getMessage());
        inquiry.setStatus("NEW");
        inquiry.setCreatedAt(LocalDateTime.now());

        return mapToDto(inquiryRepository.save(inquiry));
    }

    public List<InquiryDto> getAllInquiries() {
        return inquiryRepository.findAllByOrderByCreatedAtDesc().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public void updateStatus(Long id, String status) {
        Inquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inquiry not found"));
        inquiry.setStatus(status.toUpperCase());
        inquiryRepository.save(inquiry);
    }

    public void deleteInquiry(Long id) {
        inquiryRepository.deleteById(id);
    }

    private InquiryDto mapToDto(Inquiry inquiry) {
        InquiryDto dto = new InquiryDto();
        dto.setId(inquiry.getId());
        dto.setCustomerName(inquiry.getFullName());
        dto.setEmail(inquiry.getEmail());
        dto.setMessage(inquiry.getMessage());
        dto.setStatus(inquiry.getStatus());
        dto.setCreatedAt(inquiry.getCreatedAt());
        return dto;
    }
}