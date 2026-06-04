package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserId(Long userId); // Cư dân xem lại các phản ánh cá nhân đã gửi
    
    // Admin xem danh sách phản ánh, tự động đẩy các sự cố khẩn cấp (severity = HIGH) lên trên cùng
    List<Ticket> findAllByOrderBySeverityDescCreatedAtDesc();
}