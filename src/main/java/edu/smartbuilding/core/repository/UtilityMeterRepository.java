package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.UtilityMeter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtilityMeterRepository extends JpaRepository<UtilityMeter, Long> {
    // Lấy chỉ số điện nước đúng kỳ tháng/năm của căn hộ để Backend làm phép trừ tính sản lượng tiêu thụ
    Optional<UtilityMeter> findByApartmentIdAndMonthAndYear(Long apartmentId, Integer month, Integer year);
}