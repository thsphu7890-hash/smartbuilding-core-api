package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.repository.InvoiceRepository;
import edu.smartbuilding.core.repository.VehicleRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    /**
     * API: Lấy số liệu tổng quan hiển thị lên các thẻ (Cards) ở trang chủ Admin
     * Đường dẫn: GET /api/admin/dashboard/summary
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getDashboardSummary() {
        int currentMonth = LocalDate.now().getMonthValue();
        int currentYear = LocalDate.now().getYear();

        Map<String, Object> summary = new HashMap<>();
        
        // 1. Tổng số căn hộ trong hệ thống
        summary.put("totalApartments", apartmentRepository.count());

        // 2. Số lượng phương tiện đang chờ duyệt (PENDING) để Admin xử lý nhanh
        summary.put("pendingVehicles", vehicleRepository.countByStatus("PENDING"));

        // 3. Số lượng hóa đơn chưa thanh toán (UNPAID) của tháng hiện tại
        summary.put("unpaidInvoicesCount", invoiceRepository.countByMonthAndYearAndStatus(currentMonth, currentYear, "UNPAID"));

        // 4. Tổng doanh thu thực tế đã thu được (PAID) của tháng hiện tại
        Double revenue = invoiceRepository.sumTotalAmountByMonthAndYearAndStatus(currentMonth, currentYear, "PAID");
        summary.put("currentMonthRevenue", revenue != null ? revenue : 0.0);

        return ResponseEntity.ok(summary);
    }
}