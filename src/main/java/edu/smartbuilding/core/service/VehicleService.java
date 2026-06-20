package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.Vehicle;
import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.repository.VehicleRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    @Autowired
    @Lazy // Dùng @Lazy để tránh lỗi vòng lặp phụ thuộc (Circular Dependency) giữa Vehicle và Invoice
    private InvoiceService invoiceService;

    public List<Vehicle> getAll() {
        return vehicleRepository.findAll();
    }

    @Transactional
    public Vehicle register(Map<String, Object> body) {
        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber((String) body.get("plateNumber"));
        vehicle.setType((String) body.get("type"));
        vehicle.setBrand((String) body.get("brand"));
        vehicle.setStatus("PENDING");

        Long apartmentId = Long.valueOf(body.get("apartmentId").toString());
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new RuntimeException("Căn hộ không tồn tại!"));
        vehicle.setApartment(apartment);

        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public Vehicle approve(Long id, String status) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phương tiện!"));
        
        if (status != null) {
            vehicle.setStatus(status.toUpperCase().trim());
        }
        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // 🔥 TỰ ĐỘNG HÓA 1: Nếu duyệt xe (APPROVED) hoặc từ chối (REJECTED), cập nhật lại tiền vào hóa đơn tháng hiện tại ngay
        LocalDate now = LocalDate.now();
        invoiceService.updateVehicleFeeForCurrentMonth(vehicle.getApartment().getId(), now.getMonthValue(), now.getYear());

        return savedVehicle;
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phương tiện với ID hệ thống: " + id));
        
        Long apartmentId = vehicle.getApartment().getId();
        vehicleRepository.deleteById(id);

        // 🔥 TỰ ĐỘNG HÓA 2: Khi xóa xe, hóa đơn tháng hiện tại phải tự động trừ tiền xe này ra
        LocalDate now = LocalDate.now();
        invoiceService.updateVehicleFeeForCurrentMonth(apartmentId, now.getMonthValue(), now.getYear());
    }

    /**
     * HÀM HỖ TRỢ TÍNH PHÍ GỬI XE: Dùng cho InvoiceService khi chốt hoặc cập nhật hóa đơn.
     */
    public Double calculateTotalVehicleFee(Long apartmentId) {
        List<Vehicle> approvedVehicles = vehicleRepository.findByApartmentIdAndStatus(apartmentId, "APPROVED");
        
        return approvedVehicles.stream()
                .mapToDouble(v -> "CAR".equalsIgnoreCase(v.getType()) ? 1200000.0 : 150000.0) // Đồng bộ đơn giá (Ô tô 1.2M, Xe máy 150k)
                .sum();
    }
}