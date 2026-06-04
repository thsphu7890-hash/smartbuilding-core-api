package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.Vehicle;
import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.repository.VehicleRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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

    public Vehicle approve(Long id, String status) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phương tiện!"));
        vehicle.setStatus(status);
        return vehicleRepository.save(vehicle);
    }
}