package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.Ticket;
import edu.smartbuilding.core.entity.User;
import edu.smartbuilding.core.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    public List<Ticket> getAllForAdmin() {
        return ticketRepository.findAllByOrderBySeverityDescCreatedAtDesc();
    }

    public List<Ticket> getByUserId(Long userId) {
        return ticketRepository.findByUserId(userId);
    }

    public Ticket create(User user, Map<String, Object> body) {
        String title = (String) body.get("title");
        String content = (String) body.get("content");

        String detectedCategory = "TECHNICAL";
        String detectedSeverity = "MEDIUM";
        String aiSuggestedResponse = "Hệ thống đã ghi nhận sự cố và đang điều phối kỹ thuật viên.";

        if (content.contains("cháy") || content.contains("rò rỉ nước") || content.contains("chập điện")) {
            detectedSeverity = "HIGH";
        }

        Ticket ticket = new Ticket();
        ticket.setTitle(title);
        ticket.setContent(content);
        ticket.setCategory(detectedCategory);
        ticket.setSeverity(detectedSeverity);
        ticket.setAiResponse(aiSuggestedResponse);
        ticket.setStatus("PENDING");
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUser(user);

        return ticketRepository.save(ticket);
    }

    public Ticket updateStatus(Long id, String status, String comment) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phản ánh!"));
        ticket.setStatus(status);
        ticket.setManagerComment(comment);
        return ticketRepository.save(ticket);
    }
}