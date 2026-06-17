package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.entity.Block;
import edu.smartbuilding.core.repository.ApartmentRepository;
import edu.smartbuilding.core.repository.BlockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class ApartmentService {

    @Autowired
    private ApartmentRepository apartmentRepository;

    @Autowired
    private BlockRepository blockRepository;

    public List<Apartment> getAll() {
        return apartmentRepository.findAllByOrderByFloorAscRoomNumberAsc();
    }

    public List<Apartment> getByFilter(Integer floor, Long blockId) {
        return apartmentRepository.findByFloorAndBlockId(floor, blockId);
    }

    @Transactional
    public Apartment create(Map<String, Object> body) {
        String roomNumber = (String) body.get("roomNumber");
        
        if (roomNumber == null || !roomNumber.contains("-")) {
            throw new RuntimeException("Số phòng không hợp lệ! Định dạng đúng: A-101, B-202,...");
        }

        String blockLetter = roomNumber.split("-")[0].trim(); 

        Block block = blockRepository.findByNameEndsWith(blockLetter)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà: Block " + blockLetter));

        Integer floorValue = Integer.valueOf(body.get("floor").toString());

        // 🔥 LOGIC KIỂM TRA GIỚI HẠN SỐ PHÒNG TỐI ĐA TRÊN MỘT TẦNG
        List<Apartment> existingApartments = apartmentRepository.findByFloorAndBlockId(floorValue, block.getId());
        int MAX_ROOMS_PER_FLOOR = 12; // Thiết lập giới hạn tối đa cho mỗi tầng tại đây

        if (existingApartments.size() >= MAX_ROOMS_PER_FLOOR) {
            throw new RuntimeException("Không thể tạo! Tầng " + floorValue + " thuộc " + block.getName() 
                    + " đã đạt số phòng tối đa cho phép (" + MAX_ROOMS_PER_FLOOR + " phòng)!");
        }

        Apartment apartment = new Apartment();
        apartment.setRoomNumber(roomNumber);
        apartment.setFloor(floorValue);
        apartment.setArea(Double.valueOf(body.get("area").toString()));
        apartment.setStatus("VACANT");
        apartment.setBlock(block);

        return apartmentRepository.saveAndFlush(apartment);
    }

    @Transactional
    public Apartment updateStatus(Long id, String status) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy căn hộ!"));
        apartment.setStatus(status);
        return apartmentRepository.saveAndFlush(apartment);
    }

    // Hàm xóa đầy đủ
    @Transactional
    public void delete(Long id) {
        if (!apartmentRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy căn hộ với ID: " + id);
        }
        apartmentRepository.deleteById(id);
    }

    /**
     * Hàm lấy chi tiết của 1 tầng (Giữ nguyên cho luồng cũ không bị lỗi)
     */
    public Map<String, Object> getFloorDetailsWithSorting(Integer floor, Long blockId) {
        List<Apartment> rawList = apartmentRepository.findByFloorAndBlockId(floor, blockId);
        int totalRooms = rawList.size();
        List<Apartment> sortedApartments = rawList.stream()
                .sorted((a1, a2) -> a1.getRoomNumber().compareToIgnoreCase(a2.getRoomNumber()))
                .collect(Collectors.toList());

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("blockId", blockId);
        responseData.put("floor", floor);
        responseData.put("totalRooms", totalRooms);
        responseData.put("apartments", sortedApartments);

        return responseData;
    }

    /**
     * 🔥 HÀM MỚI CHUYÊN TRÁCH: Tính tổng số lượng căn hộ theo từng tầng và sắp xếp tầng tăng dần
     * Gọi trực tiếp native/JPQL Query từ Repository để tối ưu hóa hiệu năng
     */
    public List<Map<String, Object>> getApartmentCountByFloor() {
        return apartmentRepository.countApartmentsByFloor();
    }
}