package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.service.BlockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/blocks")
@CrossOrigin(origins = "*")
public class BlockController {

    @Autowired
    private BlockService blockService;

    // GET /api/admin/blocks
    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(blockService.getAll());
    }

    // POST /api/admin/blocks
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(blockService.create(body));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}