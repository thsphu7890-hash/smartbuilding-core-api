package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByApartmentId(Long apartmentId); // Giúp cư dân tra cứu toàn bộ danh sách hóa đơn của phòng mình
}