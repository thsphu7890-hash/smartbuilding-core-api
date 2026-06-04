package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.ResidentProfile;
import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.repository.ResidentProfileRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class ResidentProfileService {

    @Autowired
    private ResidentProfileRepository residentProfileRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    public List<ResidentProfile> getAll() {
        return residentProfileRepository.findAll();
    }

    public ResidentProfile getById(Long id) {
        return residentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân!"));
    }

    public ResidentProfile create(Map<String, Object> body) {
        ResidentProfile profile = new ResidentProfile();
        profile.setFullName((String) body.get("fullName"));
        profile.setEmail((String) body.get("email"));
        profile.setPhoneNumber((String) body.get("phoneNumber"));
        profile.setIdentityCard((String) body.get("identityCard"));
        profile.setIsOwner((Boolean) body.get("isOwner"));

        Long apartmentId = Long.valueOf(body.get("apartmentId").toString());
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new RuntimeException("Căn hộ không tồn tại!"));
        profile.setApartment(apartment);

        return residentProfileRepository.save(profile);
    }

    public void delete(Long id) {
        ResidentProfile profile = residentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân cần xóa!"));
        residentProfileRepository.delete(profile);
    }
}