package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.ResidentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ResidentProfileRepository extends JpaRepository<ResidentProfile, Long> {

    // 1. Tìm nhanh hồ sơ cư dân từ tài khoản user đang đăng nhập hệ thống
    Optional<ResidentProfile> findByUserId(Long userId);

    // 2. Tìm kiếm xem căn hộ đã có ai đăng ký làm chủ hộ (isOwner = true) chưa
    // Phục vụ trực tiếp cho bẫy logic chặn trùng chủ hộ khi Thêm/Sửa cư dân ở tầng Service
    Optional<ResidentProfile> findByApartmentIdAndIsOwnerTrue(Long apartmentId);

    // 3. (Mở rộng thêm nếu cần) Lấy danh sách thành viên ở cùng hoặc chủ hộ thuộc 1 căn hộ cụ thể
    List<ResidentProfile> findByApartmentId(Long apartmentId);

    // 4. (Mở rộng thêm nếu cần) Lấy danh sách cư dân lọc theo phân loại mối quan hệ (FAMILY, FRIEND, STRANGER)
    List<ResidentProfile> findByRelationshipType(String relationshipType);
}