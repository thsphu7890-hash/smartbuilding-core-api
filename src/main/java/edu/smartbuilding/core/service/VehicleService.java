package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.Vehicle;
import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.repository.VehicleRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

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
        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy phương tiện với ID hệ thống: " + id);
        }
        vehicleRepository.deleteById(id);
    }

    /**
     * 🔥 HÀM HỖ TRỢ TÍNH PHÍ GỬI XE: Dùng cho InvoiceService khi chốt hóa đơn tháng.
     * Chỉ lấy các xe có trạng thái APPROVED để đảm bảo tính chính xác cho công nợ.
     */
    public Double calculateTotalVehicleFee(Long apartmentId) {
        List<Vehicle> approvedVehicles = vehicleRepository.findByApartmentIdAndStatus(apartmentId, "APPROVED");
        
        return approvedVehicles.stream()
                .mapToDouble(v -> "CAR".equalsIgnoreCase(v.getType()) ? 1000000.0 : 100000.0)
                .sum();
    }
}