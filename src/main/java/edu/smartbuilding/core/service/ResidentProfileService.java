package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.ResidentProfile;
import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.repository.ResidentProfileRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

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

    /**
     * Đồng bộ phương thức: addResidentToApartment nhận apartmentId từ PathVariable của Controller
     */
    @Transactional
    public ResidentProfile addResidentToApartment(Long apartmentId, ResidentProfile profile) {
        // 1. Kiểm tra căn hộ có tồn tại không (Ví dụ: Tìm phòng A-101)
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new RuntimeException("Căn hộ không tồn tại!"));
        
        // 2. Chặn trùng chủ hộ: Tối ưu hóa bằng cách gọi trực tiếp xuống Database qua Repository
        if (Boolean.TRUE.equals(profile.getIsOwner())) {
            residentProfileRepository.findByApartmentIdAndIsOwnerTrue(apartmentId).ifPresent(owner -> {
                throw new RuntimeException("Lỗi: Căn hộ này đã có chủ hộ đăng ký trên hệ thống (" + owner.getFullName() + ")!");
            });
            // Nếu là chủ hộ, ép kiểu mối quan hệ là OWNER
            profile.setRelationshipType("OWNER");
        } else {
            // Nếu là người ở cùng, kiểm tra nếu Frontend không truyền loại quan hệ thì mặc định là ở ghép (STRANGER)
            if (profile.getRelationshipType() == null || profile.getRelationshipType().trim().isEmpty()) {
                profile.setRelationshipType("STRANGER");
            }
        }

        // 3. Liên kết cư dân với căn hộ
        profile.setApartment(apartment);

        // 4. Nếu là chủ hộ đầu tiên dọn vào, tự động chuyển trạng thái phòng sang OCCUPIED (Đã có người ở)
        if (Boolean.TRUE.equals(profile.getIsOwner())) {
            apartment.setStatus("OCCUPIED");
            apartmentRepository.save(apartment);
        }

        // 5. Lưu hồ sơ cư dân
        return residentProfileRepository.save(profile);
    }

    /**
     * Bổ sung phương thức: update để xử lý yêu cầu PUT từ Controller
     */
    @Transactional
    public ResidentProfile update(Long id, ResidentProfile profileDetails) {
        ResidentProfile existingProfile = residentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ cư dân cần cập nhật!"));

        // Kiểm tra trùng chủ hộ khi cập nhật thông tin tài khoản cư dân
        if (Boolean.TRUE.equals(profileDetails.getIsOwner()) && !Boolean.TRUE.equals(existingProfile.getIsOwner())) {
            residentProfileRepository.findByApartmentIdAndIsOwnerTrue(existingProfile.getApartment().getId()).ifPresent(owner -> {
                if (!owner.getId().equals(id)) {
                    throw new RuntimeException("Lỗi: Không thể đổi thành Chủ hộ vì căn hộ này đã có chủ hộ khác là " + owner.getFullName() + "!");
                }
            });
            existingProfile.setRelationshipType("OWNER");
        } else if (Boolean.FALSE.equals(profileDetails.getIsOwner())) {
            // Nếu hạ quyền từ chủ hộ xuống thành thành viên, cập nhật lại phân loại theo request truyền lên
            if (profileDetails.getRelationshipType() != null && !profileDetails.getRelationshipType().trim().isEmpty()) {
                existingProfile.setRelationshipType(profileDetails.getRelationshipType());
            } else {
                existingProfile.setRelationshipType("STRANGER");
            }
        } else if (profileDetails.getRelationshipType() != null) {
            // Cập nhật phân loại ở cùng (FAMILY, FRIEND, STRANGER) khi người đó không phải chủ hộ
            existingProfile.setRelationshipType(profileDetails.getRelationshipType());
        }

        existingProfile.setFullName(profileDetails.getFullName());
        existingProfile.setEmail(profileDetails.getEmail());
        existingProfile.setPhoneNumber(profileDetails.getPhoneNumber());
        existingProfile.setIdentityCard(profileDetails.getIdentityCard());
        existingProfile.setIsOwner(profileDetails.getIsOwner());

        return residentProfileRepository.save(existingProfile);
    }

    @Transactional
    public void delete(Long id) {
        ResidentProfile profile = residentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân cần xóa!"));
        residentProfileRepository.delete(profile);
    }
}