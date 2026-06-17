package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    // 1. Lấy danh sách xe
    @GetMapping("/admin/vehicles")
    public ResponseEntity<?> getAllForAdmin() {
        return handleRequest(() -> vehicleService.getAll(), "Lỗi lấy danh sách phương tiện");
    }

    // 2. Cư dân đăng ký xe
    @PostMapping("/resident/vehicles")
    public ResponseEntity<?> residentRegisterVehicle(@RequestBody Map<String, Object> body) {
        return handleRequest(() -> vehicleService.register(body), "Lỗi hệ thống khi đăng ký xe");
    }

    // 3. Admin duyệt trạng thái xe
    @PutMapping("/admin/vehicles/{id}/status")
    public ResponseEntity<?> approveVehicle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String status = (String) body.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Trạng thái không được để trống!"));
        }
        return handleRequest(() -> vehicleService.approve(id, status), "Lỗi hệ thống khi duyệt xe");
    }

    // 4. Admin xóa xe
    @DeleteMapping("/admin/vehicles/{id}")
    public ResponseEntity<?> deleteVehicle(@PathVariable Long id) {
        return handleRequest(() -> {
            vehicleService.delete(id);
            return Map.of("message", "Đã xóa phương tiện thành công!", "id", id);
        }, "Lỗi hệ thống khi xóa phương tiện");
    }

    /**
     * Phương thức bọc (Wrapper) để tái sử dụng logic xử lý lỗi
     */
    private ResponseEntity<?> handleRequest(RequestExecutor executor, String errorMessage) {
        try {
            return ResponseEntity.ok(executor.execute());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", errorMessage + ": " + e.getMessage()));
        }
    }

    @FunctionalInterface
    private interface RequestExecutor {
        Object execute();
    }
}