package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.service.UtilityMeterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/utility-meters")
@CrossOrigin(origins = "*")
public class UtilityMeterController {

    @Autowired
    private UtilityMeterService utilityMeterService;

    // POST /api/admin/utility-meters (Kỹ thuật ghi số điện nước định kỳ) [cite: 82, 84]
    @PostMapping
    public ResponseEntity<?> recordMeter(@RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(utilityMeterService.record(body));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}