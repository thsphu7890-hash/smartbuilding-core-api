package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.ResidentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ResidentProfileRepository extends JpaRepository<ResidentProfile, Long> {
    Optional<ResidentProfile> findByUserId(Long userId); // Tìm nhanh hồ sơ cư dân từ tài khoản đang đăng nhập
}