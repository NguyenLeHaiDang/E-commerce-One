package com.horstore.controller;

import com.horstore.dto.UserDto;
import com.horstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserApiController {

    // Inject Interface thay vì Impl để chuẩn cấu trúc
    private final UserService userService;

    @GetMapping
    public List<UserDto> getAll() {
        return userService.getAllUserDtos(); // Gọi hàm mới trả về DTO
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody UserDto dto) {
        try {
            return ResponseEntity.ok(userService.saveOrUpdateAdmin(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody UserDto dto) {
        try {
            dto.setId(id);
            return ResponseEntity.ok(userService.saveOrUpdateAdmin(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<?> toggleStatus(@PathVariable Integer id, @RequestParam boolean status) {
        userService.setUserStatus(id, status); // Gọi hàm gán status mới
        return ResponseEntity.ok().build();
    }
}