package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 50)
    private String category; // TECHNICAL, SECURITY, CLEANING (AI tự dán nhãn)

    @Column(nullable = false, length = 20)
    private String severity; // LOW, MEDIUM, HIGH (AI tự chấm điểm khẩn cấp)

    @Column(name = "ai_response", columnDefinition = "TEXT")
    private String aiResponse; // Gợi ý xử lý nhanh tự động từ Gemini AI

    @Column(nullable = false, length = 20)
    private String status; // PENDING, IN_PROGRESS, RESOLVED

    @Column(name = "manager_comment", columnDefinition = "TEXT")
    private String managerComment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}