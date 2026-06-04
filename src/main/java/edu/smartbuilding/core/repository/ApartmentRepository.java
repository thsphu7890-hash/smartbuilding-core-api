package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    // Phục vụ API tìm kiếm căn hộ theo tầng lầu và block của admin
    List<Apartment> findByFloorAndBlockId(Integer floor, Long blockId);
}