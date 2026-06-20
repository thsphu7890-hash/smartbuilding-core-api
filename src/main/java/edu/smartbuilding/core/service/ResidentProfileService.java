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
     * Thêm cư dân mới vào căn hộ (Xử lý đặc biệt cho Trẻ em / Thành viên không có CCCD)
     */
    @Transactional
    public ResidentProfile addResidentToApartment(Long apartmentId, ResidentProfile profile) {
        // 1. Kiểm tra căn hộ có tồn tại không
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new RuntimeException("Căn hộ không tồn tại!"));
        
        // 2. Chặn trùng chủ hộ và cấu hình định danh pháp lý
        if (Boolean.TRUE.equals(profile.getIsOwner())) {
            residentProfileRepository.findByApartmentIdAndIsOwnerTrue(apartmentId).ifPresent(owner -> {
                throw new RuntimeException("Lỗi: Căn hộ này đã có chủ hộ đăng ký trên hệ thống (" + owner.getFullName() + ")!");
            });
            profile.setRelationshipType("OWNER");

            // CHỦ HỘ THÌ BẮT BUỘC PHẢI CÓ CCCD
            if (profile.getIdentityCard() == null || profile.getIdentityCard().trim().isEmpty()) {
                throw new RuntimeException("Lỗi: Chủ hộ bắt buộc phải có số Căn cước công dân / Hộ chiếu!");
            }
        } else {
            // NẾU LÀ THÀNH VIÊN KHÁC (FAMILY, CHILD, STRANGER...)
            if (profile.getRelationshipType() == null || profile.getRelationshipType().trim().isEmpty()) {
                profile.setRelationshipType("STRANGER");
            }
            
            // Chuẩn hóa chuỗi trống về null để tránh lỗi lỗi ràng buộc UNIQUE trống dưới Database cho Trẻ em/Thành viên
            if (profile.getIdentityCard() == null || profile.getIdentityCard().trim().isEmpty()) {
                profile.setIdentityCard(null);
            }
            if (profile.getPhoneNumber() == null || profile.getPhoneNumber().trim().isEmpty()) {
                profile.setPhoneNumber(null);
            }
            if (profile.getEmail() == null || profile.getEmail().trim().isEmpty()) {
                profile.setEmail(null);
            }
        }

        // 3. Liên kết cư dân với căn hộ
        profile.setApartment(apartment);

        // 4. Nếu là chủ hộ dọn vào, tự động chuyển trạng thái phòng sang OCCUPIED (Đã có người ở)
        if (Boolean.TRUE.equals(profile.getIsOwner())) {
            apartment.setStatus("OCCUPIED");
            apartmentRepository.save(apartment);
        }

        // 5. Lưu hồ sơ cư dân
        return residentProfileRepository.save(profile);
    }

    /**
     * Cập nhật thông tin cư dân (Đồng bộ logic cho phép gỡ bỏ/để trống thông tin định danh của Trẻ em)
     */
    @Transactional
    public ResidentProfile update(Long id, ResidentProfile profileDetails) {
        ResidentProfile existingProfile = residentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ cư dân cần cập nhật!"));

        // Kiểm tra logic Chủ hộ khi cập nhật thay đổi quyền sở hữu
        if (Boolean.TRUE.equals(profileDetails.getIsOwner())) {
            // Nếu đổi từ thành viên lên thành chủ hộ -> Check trùng
            if (!Boolean.TRUE.equals(existingProfile.getIsOwner())) {
                residentProfileRepository.findByApartmentIdAndIsOwnerTrue(existingProfile.getApartment().getId()).ifPresent(owner -> {
                    if (!owner.getId().equals(id)) {
                        throw new RuntimeException("Lỗi: Không thể đổi thành Chủ hộ vì căn hộ này đã có chủ hộ khác là " + owner.getFullName() + "!");
                    }
                });
            }
            
            // Chủ hộ sau khi cập nhật bắt buộc phải có CCCD
            if (profileDetails.getIdentityCard() == null || profileDetails.getIdentityCard().trim().isEmpty()) {
                throw new RuntimeException("Lỗi: Chủ hộ bắt buộc phải nhập số Căn cước công dân!");
            }
            existingProfile.setRelationshipType("OWNER");
        } else {
            // Nếu không phải hoặc hạ quyền xuống thành thành viên thường
            if (profileDetails.getRelationshipType() != null && !profileDetails.getRelationshipType().trim().isEmpty()) {
                existingProfile.setRelationshipType(profileDetails.getRelationshipType());
            } else {
                existingProfile.setRelationshipType("STRANGER");
            }
        }

        // Gán dữ liệu cơ bản
        existingProfile.setFullName(profileDetails.getFullName());
        existingProfile.setIsOwner(profileDetails.getIsOwner());

        // Chuẩn hóa dữ liệu cập nhật (Nếu thành viên thường hoặc trẻ em xóa bỏ Email/SĐT/CCCD thì ép về null)
        if (!Boolean.TRUE.equals(profileDetails.getIsOwner())) {
            existingProfile.setIdentityCard(
                (profileDetails.getIdentityCard() == null || profileDetails.getIdentityCard().trim().isEmpty()) ? null : profileDetails.getIdentityCard()
            );
            existingProfile.setPhoneNumber(
                (profileDetails.getPhoneNumber() == null || profileDetails.getPhoneNumber().trim().isEmpty()) ? null : profileDetails.getPhoneNumber()
            );
            existingProfile.setEmail(
                (profileDetails.getEmail() == null || profileDetails.getEmail().trim().isEmpty()) ? null : profileDetails.getEmail()
            );
        } else {
            existingProfile.setIdentityCard(profileDetails.getIdentityCard());
            existingProfile.setPhoneNumber(profileDetails.getPhoneNumber());
            existingProfile.setEmail(profileDetails.getEmail());
        }

        return residentProfileRepository.save(existingProfile);
    }

    @Transactional
    public void delete(Long id) {
        ResidentProfile profile = residentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân cần xóa!"));
        residentProfileRepository.delete(profile);
    }
}