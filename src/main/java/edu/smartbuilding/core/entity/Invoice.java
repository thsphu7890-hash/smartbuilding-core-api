package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer month; // Kỳ hóa đơn của tháng nào [cite: 39]

    @Column(nullable = false)
    private Integer year; // Kỳ hóa đơn của năm nào [cite: 39]

    @Column(name = "management_fee", nullable = false)
    private Double managementFee; // Phí quản lý vận hành (= Diện tích căn hộ * Đơn giá cấu hình tại block) [cite: 39]

    @Column(name = "electricity_fee", nullable = false)
    private Double electricityFee; // Tiền điện tiêu thụ trong kỳ [cite: 39]

    @Column(name = "water_fee", nullable = false)
    private Double waterFee; // Đổi từ water_fee thành waterFee

    @Column(name = "vehicle_fee", nullable = false)
    private Double vehicleFee; // Tổng tiền phí gửi xe máy + ô tô cố định cộng dồn [cite: 39]

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount; // Tổng số tiền phải nộp (= Phí quản lý + Điện + Nước + Xe) [cite: 39]

    @Column(nullable = false, length = 20)
    private String status; // Trạng thái thanh toán (UNPAID, PAID) [cite: 39]

    @Column(name = "payment_date")
    private LocalDateTime paymentDate; // Thời gian hệ thống ghi nhận đóng tiền thành công [cite: 39]

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment; // Hóa đơn áp dụng cho căn hộ nào [cite: 39]
}