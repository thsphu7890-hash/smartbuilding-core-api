package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plate_number", nullable = false, unique = true, length = 20)
    private String plateNumber; // Biển số xe đăng ký gửi hầm (Ví dụ: 59A-123.45)

    @Column(nullable = false, length = 20)
    private String type; // Phân loại phương tiện (Ví dụ: BIKE, CAR)

    @Column(length = 50)
    private String brand; // Hãng sản xuất xe (Ví dụ: Toyota Camry, Honda)

    @Column(nullable = false, length = 20)
    private String status; // Trạng thái duyệt: PENDING, APPROVED, REJECTED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment; // Xe thuộc sở hữu và tính phí định kỳ vào căn hộ nào
}