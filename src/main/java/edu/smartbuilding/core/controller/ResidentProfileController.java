package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.ResidentProfile;
import edu.smartbuilding.core.service.ResidentProfileService;
import edu.smartbuilding.core.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/residents")
@CrossOrigin(origins = "*")
public class ResidentProfileController {

    @Autowired
    private ResidentProfileService residentProfileService;

    @Autowired
    private UserService userService;

    /**
     * Hàm phụ trợ dẹt hóa Object Entity sang Map cấu trúc phẳng.
     * ĐÃ BỔ SUNG LẠI: relationshipType để hỗ trợ phân loại cư dân thường và trẻ em (CHILD) lên Frontend.
     */
    private Map<String, Object> convertToResponseMap(ResidentProfile res) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", res.getId());
        map.put("fullName", res.getFullName());
        map.put("email", res.getEmail());
        map.put("phoneNumber", res.getPhoneNumber());
        map.put("identityCard", res.getIdentityCard());
        map.put("isOwner", res.getIsOwner()); // Quyền sở hữu pháp lý (true/false)
        map.put("relationshipType", res.getRelationshipType()); // Đã trả về phân loại chi tiết (OWNER, CHILD, FAMILY, FRIEND, STRANGER)
        map.put("userId", res.getUser() != null ? res.getUser().getId() : null);
        map.put("apartmentId", res.getApartment() != null ? res.getApartment().getId() : null);
        map.put("roomNumber", res.getRoomNumber()); // Trả ra số phòng hiển thị
        return map;
    }

    private List<Map<String, Object>> convertToResponseList(List<ResidentProfile> residents) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ResidentProfile r : residents) {
            list.add(convertToResponseMap(r));
        }
        return list;
    }

    // 1. GET /api/admin/residents
    // Nghiệp vụ: Lấy danh sách toàn bộ hồ sơ cư dân trong hệ thống
    @GetMapping
    public ResponseEntity<?> getAll() {
        List<ResidentProfile> residents = residentProfileService.getAll();
        return ResponseEntity.ok(convertToResponseList(residents));
    }

    // 2. GET /api/admin/residents/{id}
    // Nghiệp vụ: Lấy thông tin chi tiết của một cư dân theo ID cụ thể
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            ResidentProfile resident = residentProfileService.getById(id);
            return ResponseEntity.ok(convertToResponseMap(resident));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 3. POST /api/admin/residents/add-to-apartment/{apartmentId}
     * Nghiệp vụ: Tiếp nhận, thêm mới hồ sơ cư dân vào một căn hộ (Hỗ trợ bỏ qua CCCD/SĐT/Email nếu relationshipType là CHILD)
     */
    @PostMapping("/add-to-apartment/{apartmentId}")
    public ResponseEntity<?> addResident(@PathVariable Long apartmentId, @RequestBody ResidentProfile profile) {
        try {
            ResidentProfile savedResident = residentProfileService.addResidentToApartment(apartmentId, profile);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToResponseMap(savedResident));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 4. PUT /api/admin/residents/{id}
     * Nghiệp vụ: Cập nhật thông tin chi tiết của cư dân, tự động chuẩn hóa null cho các trường định danh khi hạ quyền hoặc đổi loại sang trẻ em
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ResidentProfile profileDetails) {
        try {
            ResidentProfile updatedResident = residentProfileService.update(id, profileDetails);
            return ResponseEntity.ok(convertToResponseMap(updatedResident));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 5. POST /api/admin/residents/{id}/create-account
    // Nghiệp vụ: Cấp tài khoản đăng nhập hệ thống (`ROLE_RESIDENT`) cho cư dân dựa trên mã hồ sơ
    @PostMapping("/{id}/create-account")
    public ResponseEntity<?> createAccount(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(userService.createResidentAccount(id, body));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 6. DELETE /api/admin/residents/{id}
    // Nghiệp vụ: Xóa hồ sơ cư dân khỏi hệ thống quản lý
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            residentProfileService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Xóa hồ sơ cư dân thành công!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}