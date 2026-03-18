package com.horstore.repository;

import com.horstore.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    // Phương thức tìm kiếm Role theo tên để gán khi đăng ký
    Optional<Role> findByRoleName(String roleName);
}