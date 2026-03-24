package com.horstore.controller;

import com.horstore.dto.InquiryDto;
import com.horstore.service.InquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inquiries")
@RequiredArgsConstructor
public class InquiryApiController {

    private final InquiryService inquiryService;

    // ==========================================
    // DÀNH CHO KHÁCH HÀNG (TRANG CHỦ)
    // ==========================================

    // Nhận dữ liệu khi khách bấm nút "SEND INQUIRY"
    @PostMapping("/submit")
    public ResponseEntity<?> submitInquiry(@RequestBody InquiryDto dto) {
        try {
            InquiryDto createdInquiry = inquiryService.createInquiry(dto);
            return ResponseEntity.ok(createdInquiry);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send message: " + e.getMessage());
        }
    }

    // ==========================================
    // DÀNH CHO ADMIN (TRANG QUẢN TRỊ)
    // ==========================================

    // Lấy toàn bộ danh sách tin nhắn để hiển thị lên bảng
    @GetMapping
    public List<InquiryDto> getAll() {
        return inquiryService.getAllInquiries();
    }

    // Cập nhật trạng thái tin nhắn (Từ NEW sang REPLIED)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            inquiryService.updateStatus(id, status);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to update status: " + e.getMessage());
        }
    }

    // Xóa/Đóng tin nhắn
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            inquiryService.deleteInquiry(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to delete inquiry: " + e.getMessage());
        }
    }
}