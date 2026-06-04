package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.service.ResidentProfileService;
import edu.smartbuilding.core.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/residents")
@CrossOrigin(origins = "*")
public class ResidentProfileController {

    @Autowired
    private ResidentProfileService residentProfileService;

    @Autowired
    private UserService userService;

    // GET /api/admin/residents
    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(residentProfileService.getAll());
    }

    // GET /api/admin/residents/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(residentProfileService.getById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // POST /api/admin/residents/{id}/create-account (Cấp tài khoản hệ thống cho cư dân) 
    @PostMapping("/{id}/create-account")
    public ResponseEntity<?> createAccount(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(userService.createResidentAccount(id, body));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // DELETE /api/admin/residents/{id}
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