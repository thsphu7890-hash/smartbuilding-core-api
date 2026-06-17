package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name; // Ví dụ: ROLE_ADMIN, ROLE_RESIDENT [cite: 6]

    @Column(length = 255)
    private String description;

    // CẤU HÌNH BẢNG TRUNG GIAN ROLE_PERMISSIONS Ở ĐÂY 
    @ManyToMany(fetch = FetchType.EAGER) // EAGER để khi lấy Role là lấy luôn danh sách Quyền kèm theo
    @JoinTable(
        name = "role_permissions", // Tên bảng trung gian trong DB [cite: 11]
        joinColumns = @JoinColumn(name = "role_id"), // Khóa ngoại trỏ tới bảng roles 
        inverseJoinColumns = @JoinColumn(name = "permission_id") // Khóa ngoại trỏ tới bảng permissions 
    )
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Set<Permission> permissions = new HashSet<>();
}