package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.UtilityMeter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UtilityMeterRepository extends JpaRepository<UtilityMeter, Long> {
    // Hàm chí mạng dùng để check chống trùng chỉ số chốt theo tháng/năm của từng căn hộ
    List<UtilityMeter> findByApartmentIdAndMonthAndYear(Long apartmentId, Integer month, Integer year);
}