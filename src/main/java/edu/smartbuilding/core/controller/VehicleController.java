package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    // GET /api/admin/vehicles (Ban quản lý xem toàn bộ phương tiện hầm xe)
    @GetMapping("/admin/vehicles")
    public ResponseEntity<?> getAllForAdmin() {
        return ResponseEntity.ok(vehicleService.getAll());
    }

    // POST /api/resident/vehicles (Cư dân gửi form yêu cầu đăng ký gửi xe) 
    @PostMapping("/resident/vehicles")
    public ResponseEntity<?> residentRegisterVehicle(@RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(vehicleService.register(body));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // PUT /api/admin/vehicles/{id}/status (Admin duyệt APPROVED hoặc từ chối REJECTED xe)
    @PutMapping("/admin/vehicles/{id}/status")
    public ResponseEntity<?> approveVehicle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String status = (String) body.get("status");
            return ResponseEntity.ok(vehicleService.approve(id, status));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}