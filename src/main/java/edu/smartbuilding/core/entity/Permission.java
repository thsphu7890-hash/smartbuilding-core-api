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
@Table(name = "permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name; // Mã quyền (Ví dụ: APARTMENT_CREATE, INVOICE_GENERATE) [cite: 10]

    @Column(nullable = false, length = 255)
    private String description; // Mô tả tiếng Việt [cite: 10]

    // Mối quan hệ đảo ngược (Không bắt buộc nhưng nên có để truy vấn ngược từ Permission ra Role)
    @ManyToMany(mappedBy = "permissions")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Set<Role> roles = new HashSet<>();
}