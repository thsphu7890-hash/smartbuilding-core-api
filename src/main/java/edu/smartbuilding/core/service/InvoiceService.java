package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.*;
import edu.smartbuilding.core.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    @Autowired
    private UtilityMeterRepository utilityMeterRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Lấy tất cả hóa đơn hoặc lọc nâng cao theo tháng và năm nếu có tham số truyền vào
     */
    public List<Invoice> getAll(Integer month, Integer year) {
        if (month != null && year != null) {
            // Cần đảm bảo InvoiceRepository có định nghĩa phương thức findByMonthAndYear
            return invoiceRepository.findByMonthAndYear(month, year);
        } else if (year != null) {
            return invoiceRepository.findByYear(year);
        }
        return invoiceRepository.findAll();
    }

    /**
     * Lấy danh sách hóa đơn theo ID căn hộ (Sắp xếp theo năm và tháng giảm dần)
     */
    public List<Invoice> getByApartment(Long apartmentId) {
        return invoiceRepository.findByApartmentIdOrderByYearDescMonthDesc(apartmentId);
    }

    /**
     * API: Tạo hóa đơn mới cho CHỈ 1 căn hộ cụ thể (Chốt phí tháng)
     */
    @Transactional
    public Invoice generateInvoice(Long apartmentId, Integer month, Integer year) {
        // 1. Kiểm tra căn hộ có tồn tại hay không
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy căn hộ với ID: " + apartmentId));

        // 2. Kiểm tra chống trùng hóa đơn cho căn hộ này trong tháng/năm đó
        if (invoiceRepository.findByApartmentIdAndMonthAndYear(apartmentId, month, year).isPresent()) {
            throw new RuntimeException("Căn hộ này đã được khởi tạo hóa đơn cho tháng " + month + "/" + year + " rồi!");
        }

        // 3. Tính toán các khoản chi phí
        Double managementFee = calculateManagementFee(apartment);
        
        List<UtilityMeter> m = utilityMeterRepository.findByApartmentIdAndMonthAndYear(apartmentId, month, year);
        double[] utilities = calculateUtilities(m); // [electricity, water]
        
        Double vehicleFee = calculateVehicleFee(apartmentId);

        // 4. Khởi tạo thực thể Invoice mới
        Invoice invoice = new Invoice();
        invoice.setMonth(month);
        invoice.setYear(year);
        invoice.setManagementFee(managementFee);
        invoice.setElectricityFee(utilities[0]);
        invoice.setWaterFee(utilities[1]);
        invoice.setVehicleFee(vehicleFee);
        invoice.setTotalAmount(managementFee + utilities[0] + utilities[1] + vehicleFee);
        invoice.setStatus("UNPAID");
        invoice.setApartment(apartment);

        return invoiceRepository.save(invoice);
    }

    /**
     * Tự động tính toán công nợ và tạo hóa đơn hàng loạt cho tất cả căn hộ
     */
    @Transactional
    public void generateMonthlyInvoices(Integer month, Integer year) {
        List<Apartment> apartments = apartmentRepository.findAll();
        List<Invoice> invoicesToSave = new ArrayList<>();

        for (Apartment apartment : apartments) {
            if (invoiceRepository.findByApartmentIdAndMonthAndYear(apartment.getId(), month, year).isPresent()) {
                continue;
            }

            Double managementFee = calculateManagementFee(apartment);
            List<UtilityMeter> m = utilityMeterRepository.findByApartmentIdAndMonthAndYear(apartment.getId(), month, year);
            double[] utilities = calculateUtilities(m);
            Double vehicleFee = calculateVehicleFee(apartment.getId());

            Invoice invoice = new Invoice();
            invoice.setMonth(month);
            invoice.setYear(year);
            invoice.setManagementFee(managementFee);
            invoice.setElectricityFee(utilities[0]);
            invoice.setWaterFee(utilities[1]);
            invoice.setVehicleFee(vehicleFee);
            invoice.setTotalAmount(managementFee + utilities[0] + utilities[1] + vehicleFee);
            invoice.setStatus("UNPAID");
            invoice.setApartment(apartment);

            invoicesToSave.add(invoice);
        }

        if (!invoicesToSave.isEmpty()) {
            invoiceRepository.saveAll(invoicesToSave);
        }
    }

    /**
     * Cập nhật trạng thái hóa đơn linh hoạt dựa trên tham số truyền vào
     */
    @Transactional
    public Invoice updateStatus(Long id, String status) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + id));
        
        invoice.setStatus(status);
        
        if ("PAID".equalsIgnoreCase(status)) {
            invoice.setPaymentDate(LocalDateTime.now());
        } else {
            invoice.setPaymentDate(null);
        }

        return invoiceRepository.save(invoice);
    }

    // --- Các hàm hỗ trợ tính toán tách biệt (Helper Methods) ---

    private Double calculateManagementFee(Apartment apt) {
        double price = (apt.getBlock() != null && apt.getBlock().getServicePrice() != null) 
                       ? apt.getBlock().getServicePrice() : 0.0;
        return (apt.getArea() != null) ? apt.getArea() * price : 0.0;
    }

    private double[] calculateUtilities(List<UtilityMeter> meters) {
        if (meters.isEmpty()) return new double[]{0.0, 0.0};
        UtilityMeter m = meters.get(0);
        double elec = Math.max(0, m.getNewElectricity() - m.getOldElectricity()) * 2500.0;
        double water = Math.max(0, m.getNewWater() - m.getOldWater()) * 10000.0;
        return new double[]{elec, water};
    }

    private Double calculateVehicleFee(Long apartmentId) {
        return vehicleRepository.findByApartmentIdAndStatus(apartmentId, "APPROVED")
                .stream()
                .mapToDouble(v -> "CAR".equalsIgnoreCase(v.getType()) ? 1200000.0 : 150000.0)
                .sum();
    }
    /**
     * Xác nhận cập nhật trạng thái thanh toán sang PAID (Chỉ nhận 1 tham số ID)
     */
    @Transactional
    public Invoice updateToPaidStatus(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + id));
        
        if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
            throw new RuntimeException("Hóa đơn này đã được thanh toán từ trước!");
        }

        invoice.setStatus("PAID");
        invoice.setPaymentDate(LocalDateTime.now());
        return invoiceRepository.save(invoice);
    }
}