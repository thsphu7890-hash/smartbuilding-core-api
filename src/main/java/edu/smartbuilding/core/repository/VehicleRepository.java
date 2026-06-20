package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    // Đếm hoặc tìm các xe ĐÃ DUYỆT (APPROVED) của một căn hộ để tính phí gửi xe tháng
    List<Vehicle> findByApartmentIdAndStatus(Long apartmentId, String status);

    long countByStatus(String status);
}