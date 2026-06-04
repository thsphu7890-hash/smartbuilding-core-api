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
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "management_fee", nullable = false)
    private Double managementFee; // Diện tích căn hộ * Đơn giá cấu hình tại Block

    @Column(name = "electricity_fee", nullable = false)
    private Double electricityFee; // Tiền điện tiêu thụ trong kỳ

    @Column(name = "water_fee", nullable = false)
    private Double waterFee; // Tiền nước tiêu thụ trong kỳ

    @Column(name = "vehicle_fee", nullable = false)
    private Double vehicleFee; // Tổng tiền phí gửi xe máy + ô tô cộng dồn

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount; // Tổng số tiền phải nộp (= Phí quản lý + Điện + Nước + Xe)

    @Column(nullable = false, length = 20)
    private String status; // UNPAID (Chưa nộp), PAID (Đã nộp)

    @Column(name = "payment_date")
    private LocalDateTime paymentDate; // Thời gian ghi nhận đóng tiền thành công

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;
}