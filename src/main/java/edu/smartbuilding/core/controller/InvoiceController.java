package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    // =========================================================================
    // ENDPOINTS DÀNH CHO RESIDENT (CƯ DÂN)
    // =========================================================================

    @GetMapping("/resident/invoices")
    public ResponseEntity<?> getInvoicesByApartment(@RequestParam Long apartmentId) {
        if (apartmentId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng truyền tham số apartmentId!"));
        }
        return ResponseEntity.ok(invoiceService.getByApartment(apartmentId));
    }

    // =========================================================================
    // ENDPOINTS DÀNH CHO ADMIN (BAN QUẢN LÝ)
    // =========================================================================

    /**
     * API: Lấy tất cả hóa đơn (Hỗ trợ lọc theo tháng/năm)
     */
    @GetMapping("/admin/invoices")
    public ResponseEntity<?> getAllInvoices(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(invoiceService.getAll(month, year));
    }

    /**
     * API: Tạo hóa đơn mới cho 1 căn hộ (Chốt phí tháng)
     */
    @PostMapping("/admin/invoices/generate")
    public ResponseEntity<?> generateInvoice(@RequestBody Map<String, Object> body) {
        try {
            Long apartmentId = Long.valueOf(body.get("apartmentId").toString());
            Integer month = Integer.valueOf(body.get("month").toString());
            Integer year = Integer.valueOf(body.get("year").toString());
            
            return ResponseEntity.ok(invoiceService.generateInvoice(apartmentId, month, year));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Không thể tạo hóa đơn: " + e.getMessage()));
        }
    }

    /**
     * API: Cập nhật trạng thái thanh toán (PAID/UNPAID)
     */
    @PutMapping("/admin/invoices/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        return ResponseEntity.ok(invoiceService.updateStatus(id, status));
    }
}