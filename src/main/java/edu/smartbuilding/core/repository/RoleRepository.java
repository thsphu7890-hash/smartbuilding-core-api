package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name); // Tìm nhanh vai trò bằng tên (Ví dụ: ROLE_ADMIN)
    boolean existsByName(String name);      // Thêm hàm này để kiểm tra trùng lặp khi tạo Role mới
}