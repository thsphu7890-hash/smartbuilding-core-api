package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.User;
import edu.smartbuilding.core.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> body) {
        try {
            User user = userService.login(body);
            return ResponseEntity.ok(Map.of(
                "message", "Đăng nhập thành công!",
                "username", user.getUsername(),
                "role", user.getRole().getName(),
                "status", user.getStatus()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}