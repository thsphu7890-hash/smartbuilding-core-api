package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "resident_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResidentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;

    @Column(name = "identity_card", nullable = false, unique = true, length = 20)
    private String identityCard;

    @Column(name = "is_owner", nullable = false)
    private Boolean isOwner;

    // 🔥 CỘT MỚI THÊM: Lưu trữ phân loại mối quan hệ ở cùng (Giá trị: OWNER, FAMILY, FRIEND, STRANGER)
    @Column(name = "relationship_type", nullable = false, length = 30)
    private String relationshipType;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "residents"})
    private Apartment apartment;

    // Trường tạm thời phục vụ xuất chuỗi JSON trực tiếp cho Frontend (Không sinh cột trong DB)
    @Transient
    private String roomNumber;

    /**
     * Hàm Getter tùy chỉnh: Tự động nối chuỗi thông tin chi tiết căn hộ, tầng, tòa 
     * Kết quả trả ra JSON sẽ có dạng: "A-101 (Block A - Tầng 1)"
     */
    public String getRoomNumber() {
        if (this.apartment != null) {
            String room = this.apartment.getRoomNumber(); // Lấy "A-101"
            Integer floorNum = this.apartment.getFloor(); // Lấy tầng, ví dụ: 1
            
            // Kiểm tra nếu thực thể Apartment có liên kết và lấy được tên Block
            if (this.apartment.getBlock() != null) {
                String blockName = this.apartment.getBlock().getName(); // Lấy "Block A" hoặc "Tòa A"
                return room + " (" + blockName + " - Tầng " + floorNum + ")";
            }
            
            return room + " (Tầng " + floorNum + ")";
        }
        return null;
    }
}