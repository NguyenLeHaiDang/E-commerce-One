package com.horstore.repository;

import com.horstore.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    // Tự động sắp xếp tin nhắn: Mới nhất xếp trên cùng
    List<Inquiry> findAllByOrderByCreatedAtDesc();

}