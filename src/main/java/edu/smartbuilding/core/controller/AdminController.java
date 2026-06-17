package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.User;
import edu.smartbuilding.core.service.InvoiceService;
import edu.smartbuilding.core.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private InvoiceService invoiceService;

    // =========================================================================
    // 1. PHÂN HỆ QUẢN LÝ CƯ DÂN & TÀI KHOẢN
    // =========================================================================

    /**
     * API: Cấp tài khoản hệ thống cho cư dân từ ID Hồ sơ nhân khẩu có sẵn
     * Đường dẫn: POST /api/admin/residents/{id}/account
     */
    @PostMapping("/residents/{id}/account")
    public ResponseEntity<?> createAccountForResident(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            User user = userService.createResidentAccount(id, body);
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Cấp tài khoản cư dân thành công!");
            response.put("username", user.getUsername());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // =========================================================================
    // 2. PHÂN HỆ QUẢN LÝ HÓA ĐƠN & TÀI CHÍNH (INVOICES)
    // =========================================================================

    /**
     * API: Chạy thuật toán tự động quét tính toán tiền và xuất hóa đơn hàng loạt (Batch Processing)
     * Đường dẫn: POST /api/admin/invoices/generate-all
     */
    @PostMapping("/invoices/generate-all")
    public ResponseEntity<?> triggerMonthlyInvoices(@RequestBody Map<String, Object> body) {
        try {
            Integer month = (Integer) body.get("month");
            Integer year = (Integer) body.get("year");
            
            if (month == null || year == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập đầy đủ tháng và năm!"));
            }

            invoiceService.generateMonthlyInvoices(month, year);
            
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Đã quét dữ liệu và khởi tạo hóa đơn tháng " + month + "/" + year + " thành công!");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * API: Xác nhận cư dân đóng tiền mặt trực tiếp tại quầy, cập nhật trạng thái hóa đơn sang PAID
     * Đường dẫn: PUT /api/admin/invoices/{id}/payment-status
     */
    @PutMapping("/invoices/{id}/payment-status")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id) {
        try {
            invoiceService.updateToPaidStatus(id);
            
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Xác nhận đóng tiền mặt và cập nhật trạng thái hóa đơn thành công!");
            response.put("invoiceId", id);
            response.put("status", "PAID");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Không thể cập nhật trạng thái thanh toán!",
                "details", e.getMessage()
            ));
        }
    }
}