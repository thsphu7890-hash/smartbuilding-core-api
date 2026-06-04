package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.User;
import edu.smartbuilding.core.service.InvoiceService;
import edu.smartbuilding.core.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private InvoiceService invoiceService;

    // API Cấp tài khoản hệ thống cho cư dân từ ID Hồ sơ
    @PostMapping("/residents/{id}/account")
    public ResponseEntity<?> createAccountForResident(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            User user = userService.createResidentAccount(id, body);
            return ResponseEntity.ok(Map.of(
                "message", "Cấp tài khoản cư dân thành công!",
                "username", user.getUsername()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // API Chạy thuật toán tự động quét tính toán tiền và xuất hóa đơn hàng loạt
    // ĐÃ ĐỔI ĐƯỜNG DẪN THÀNH /invoices/generate-all ĐỂ TRÁNH TRÙNG LẶP RÚTER
    @PostMapping("/invoices/generate-all")
    public ResponseEntity<?> triggerMonthlyInvoices(@RequestBody Map<String, Object> body) {
        try {
            Integer month = (Integer) body.get("month");
            Integer year = (Integer) body.get("year");
            
            if (month == null || year == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập đầy đủ tháng và năm!"));
            }

            invoiceService.generateMonthlyInvoices(month, year);
            return ResponseEntity.ok(Map.of("message", "Đã quét dữ liệu và khởi tạo hóa đơn tháng " + month + "/" + year + " thành công!"));
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }
}