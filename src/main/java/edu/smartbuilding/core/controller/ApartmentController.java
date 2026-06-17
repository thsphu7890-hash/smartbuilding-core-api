package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.service.ApartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/apartments")
@CrossOrigin(origins = "*")
public class ApartmentController {

    @Autowired
    private ApartmentService apartmentService;

    // Hàm bổ trợ chuyển đổi Object Entity sang Map dẹt tránh vòng lặp JSON
    private List<Map<String, Object>> convertToResponseList(List<Apartment> apartments) {
        List<Map<String, Object>> customList = new ArrayList<>();
        for (Apartment apt : apartments) {
            Map<String, Object> map = new LinkedHashMap<>(); 
            map.put("id", apt.getId());
            map.put("roomNumber", apt.getRoomNumber());
            map.put("floor", apt.getFloor());
            map.put("area", apt.getArea());
            map.put("status", apt.getStatus());
            map.put("blockId", apt.getBlock() != null ? apt.getBlock().getId() : null);
            map.put("blockName", apt.getBlock() != null ? apt.getBlock().getName() : "N/A");
            customList.add(map);
        }
        return customList;
    }

    // 1. API: Tạo căn hộ mới (Đã dính bẫy logic chặn max phòng bên Service)
    @PostMapping
    public ResponseEntity<?> createApartment(@RequestBody Map<String, Object> body) {
        try {
            if (!body.containsKey("blockId") || body.get("blockId") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng truyền blockId hợp lệ!"));
            }

            Apartment savedApartment = apartmentService.create(body);
            
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Tạo căn hộ thành công!");
            response.put("id", savedApartment.getId());
            response.put("roomNumber", savedApartment.getRoomNumber());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Không thể tạo căn hộ mới!",
                "details", e.getMessage() != null ? e.getMessage() : "Lỗi ràng buộc dữ liệu!"
            ));
        }
    }

    // 2. API: Xem danh sách (ĐÃ ỔN ĐỊNH BẰNG CÁCH GỌI HÀM CỦA SERVICE)
    @SuppressWarnings("unchecked")
    @GetMapping
    public ResponseEntity<?> getApartments(
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Long blockId) {
        try {
            // Trường hợp TH1: Admin chọn xem theo bộ lọc Tầng + Tòa
            if (floor != null && blockId != null) {
                // Gọi hàm xử lý gộp chuyên nghiệp của Service (Có chặn max, tính tổng, sắp xếp)
                Map<String, Object> serviceData = apartmentService.getFloorDetailsWithSorting(floor, blockId);
                
                // Trích xuất danh sách Entity thô đã được sắp xếp bên trong Map
                List<Apartment> sortedRawList = (List<Apartment>) serviceData.get("apartments");
                
                // Đi qua hàm convert format dẹt quen thuộc của ông
                List<Map<String, Object>> formattedApartments = convertToResponseList(sortedRawList);
                
                // Đóng gói lại thành cấu trúc JSON cuối cùng
                Map<String, Object> finalResponse = new LinkedHashMap<>();
                finalResponse.put("blockId", serviceData.get("blockId"));
                finalResponse.put("floor", serviceData.get("floor"));
                finalResponse.put("totalRooms", serviceData.get("totalRooms"));
                finalResponse.put("apartments", formattedApartments);
                
                return ResponseEntity.ok(finalResponse);
            } 
            
            // Trường hợp TH2: Admin không truyền param lọc, bốc ALL danh sách phẳng lên
            List<Apartment> allApartments = apartmentService.getAll();
            return ResponseEntity.ok(convertToResponseList(allApartments));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    // 🔥 HÀM MỚI BỔ SUNG: API Thống kê số lượng căn hộ theo từng tầng (Sắp xếp tầng tăng dần)
    // 5. API: Thống kê số lượng căn hộ theo từng tầng (Sắp xếp tầng tăng dần)
    @GetMapping("/count-by-floor")
    public ResponseEntity<?> getApartmentCountByFloor() {
        try {
            // Gọi hàm mới vừa thêm từ Service, trả về đúng kiểu dữ liệu List<Map<String, Object>>
            List<Map<String, Object>> stats = apartmentService.getApartmentCountByFloor(); 
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Lỗi hệ thống khi thống kê tầng: " + e.getMessage()));
        }
    }

    // 3. API: Cập nhật trạng thái
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateApartmentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            Apartment updated = apartmentService.updateStatus(id, status);
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Cập nhật trạng thái căn hộ thành công!");
            response.put("id", updated.getId());
            response.put("status", updated.getStatus());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 4. API: Xóa căn hộ theo ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApartment(@PathVariable Long id) {
        try {
            apartmentService.delete(id);
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Đã xóa căn hộ thành công!");
            response.put("id", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Không thể xóa căn hộ!",
                "details", e.getMessage()
            ));
        }
    }
}