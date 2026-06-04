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

    // GET /api/admin/invoices (Admin xem danh sách toàn bộ hóa đơn chung cư)
    @GetMapping("/admin/invoices")
    public ResponseEntity<?> getAllForAdmin() {
        return ResponseEntity.ok(invoiceService.getAll());
    }

    // GET /api/resident/invoices (Cư dân tra cứu toàn bộ hóa đơn thuộc phòng hiện tại)
    @GetMapping("/resident/invoices")
    public ResponseEntity<?> getInvoicesByApartment(@RequestParam Long apartmentId) {
        return ResponseEntity.ok(invoiceService.getByApartment(apartmentId));
    }

    // POST /api/admin/invoices/generate (Kích hoạt chạy Batch Processing xuất hóa đơn tháng qua Query Params)
    @PostMapping("/admin/invoices/generate")
    public ResponseEntity<?> generateInvoices(
            @RequestParam Integer month,
            @RequestParam Integer year) {
        try {
            // Thêm kiểm tra dữ liệu để tránh lỗi hệ thống nếu truyền thiếu Params
            if (month == null || year == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng truyền đầy đủ tham số month và year!"));
            }

            invoiceService.generateMonthlyInvoices(month, year);
            return ResponseEntity.ok(Map.of("message", "Xuất hóa đơn tháng " + month + "/" + year + " thành công!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // PUT /api/admin/invoices/{id}/payment-status (Xác nhận cư dân đóng tiền trực tiếp tại quầy)
    @PutMapping("/admin/invoices/{id}/payment-status")
    public ResponseEntity<?> payInvoice(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(invoiceService.pay(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}