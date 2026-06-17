package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Map;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    
    List<Apartment> findAllByOrderByFloorAscRoomNumberAsc();
    List<Apartment> findByBlockId(Long blockId);
    List<Apartment> findByFloorAndBlockId(Integer floor, Long blockId);
    List<Apartment> findByFloorAndBlockIdOrderByRoomNumberAsc(Integer floor, Long blockId);

    // THÊM HÀM NÀY: Gom nhóm theo tầng và đếm số phòng, xếp tăng dần
    @Query("SELECT a.floor AS floor, COUNT(a) AS totalApartments " +
           "FROM Apartment a " +
           "GROUP BY a.floor " +
           "ORDER BY a.floor ASC")
    List<Map<String, Object>> countApartmentsByFloor();
}