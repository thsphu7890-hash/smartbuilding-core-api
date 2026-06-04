package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.Ticket;
import edu.smartbuilding.core.entity.User;
import edu.smartbuilding.core.repository.UserRepository;
import edu.smartbuilding.core.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserRepository userRepository;

    // GET /api/admin/tickets (Admin xem phản ánh - AI đẩy sự cố khẩn cấp HIGH lên đầu) [cite: 101, 103]
    @GetMapping("/admin/tickets")
    public ResponseEntity<?> getAllForAdmin() {
        return ResponseEntity.ok(ticketService.getAllForAdmin());
    }

    // GET /api/resident/tickets (Cư dân tra cứu xem lại danh sách phản ánh cá nhân) [cite: 136, 137]
    @GetMapping("/resident/tickets")
    public ResponseEntity<?> getResidentTickets(@RequestParam Long userId) {
        return ResponseEntity.ok(ticketService.getByUserId(userId));
    }

    // POST /api/resident/tickets (Cư dân gửi văn bản phản ánh sự cố kích hoạt AI dán nhãn) [cite: 127, 129]
    @PostMapping("/resident/tickets")
    public ResponseEntity<?> createTicket(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.get("username");
            User currentUser = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Tài khoản gửi phản ánh không tồn tại!"));

            Ticket ticket = ticketService.create(currentUser, body);
            return ResponseEntity.ok(ticket);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // PUT /api/admin/tickets/{id}/status (Ban quản lý cập nhật trạng thái xử lý sự cố thực tế) 
    @PutMapping("/admin/tickets/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String status = (String) body.get("status"); // IN_PROGRESS, RESOLVED [cite: 109]
            String managerComment = (String) body.get("managerComment"); // [cite: 110]
            return ResponseEntity.ok(ticketService.updateStatus(id, status, managerComment));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}