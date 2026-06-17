package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@Entity
@Table(name = "apartments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Apartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = false, unique = true, length = 10)
    private String roomNumber;

    @Column(nullable = false)
    private Integer floor;

    @Column(nullable = false)
    private Double area;

    @Column(nullable = false, length = 20)
    private String status; // VACANT (Trống), OCCUPIED (Đã ở)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "block_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "apartments"})
    private Block block;

    // --- THÊM ĐOẠN QUAN HỆ NÀY ĐỂ ĐỒNG BỘ VỚI CONTROLLER VÀ HẾT LỖI ĐỎ ---
    @OneToMany(mappedBy = "apartment", fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"apartment", "hibernateLazyInitializer", "handler"}) 
    private List<ResidentProfile> residents;
}