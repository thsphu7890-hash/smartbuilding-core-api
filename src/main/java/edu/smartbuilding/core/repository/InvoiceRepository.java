package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    // Khai báo hàm tìm kiếm hóa đơn theo căn hộ, sắp xếp giảm dần theo năm và tháng (Hết lỗi ở hàm getByApartment)
    List<Invoice> findByApartmentIdOrderByYearDescMonthDesc(Long apartmentId);

    // Khai báo hàm kiểm tra trùng hóa đơn theo căn hộ, tháng, năm (Hết lỗi ở hàm generateMonthlyInvoices/generateInvoice)
    Optional<Invoice> findByApartmentIdAndMonthAndYear(Long apartmentId, Integer month, Integer year);

    // Tìm kiếm hóa đơn lọc theo cả tháng và năm (Giải quyết lỗi gạch đỏ 1 trong ảnh)
    List<Invoice> findByMonthAndYear(Integer month, Integer year);

    // Tìm kiếm hóa đơn lọc riêng theo năm (Giải quyết lỗi gạch đỏ 2 trong ảnh)
    List<Invoice> findByYear(Integer year);

    long countByMonthAndYearAndStatus(Integer month, Integer year, String status);

    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.month = :month AND i.year = :year AND i.status = :status")
    Double sumTotalAmountByMonthAndYearAndStatus(Integer month, Integer year, String status);
}