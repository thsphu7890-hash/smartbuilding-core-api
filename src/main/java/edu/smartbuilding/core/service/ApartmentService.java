package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.entity.Block;
import edu.smartbuilding.core.repository.ApartmentRepository;
import edu.smartbuilding.core.repository.BlockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class ApartmentService {

    @Autowired
    private ApartmentRepository apartmentRepository;

    @Autowired
    private BlockRepository blockRepository;

    public List<Apartment> getAll() {
        return apartmentRepository.findAll();
    }

    public List<Apartment> getByFilter(Integer floor, Long blockId) {
        return apartmentRepository.findByFloorAndBlockId(floor, blockId);
    }

    public Apartment create(Map<String, Object> body) {
        Apartment apartment = new Apartment();
        apartment.setRoomNumber((String) body.get("roomNumber"));
        apartment.setFloor(Integer.valueOf(body.get("floor").toString()));
        apartment.setArea(Double.valueOf(body.get("area").toString()));
        apartment.setStatus("VACANT");

        Long blockId = Long.valueOf(body.get("blockId").toString());
        Block block = blockRepository.findById(blockId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Block tòa nhà!"));
        apartment.setBlock(block);

        return apartmentRepository.save(apartment);
    }

    public Apartment updateStatus(Long id, String status) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy căn hộ!"));
        apartment.setStatus(status);
        return apartmentRepository.save(apartment);
    }
}