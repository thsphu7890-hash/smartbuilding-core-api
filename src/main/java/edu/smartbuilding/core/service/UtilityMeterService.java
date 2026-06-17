package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.UtilityMeter;
import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.repository.UtilityMeterRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class UtilityMeterService {

    @Autowired
    private UtilityMeterRepository utilityMeterRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    /**
     * Lấy danh sách toàn bộ chỉ số điện nước đã lưu
     */
    public List<UtilityMeter> getAll() {
        return utilityMeterRepository.findAll();
    }

    /**
     * Ghi nhận công tơ điện nước đầu tháng (Xử lý bọc Map động an toàn)
     */
    @Transactional
    public UtilityMeter saveMeterReading(Map<String, Object> body) {
        // 1. Phân giải và ép kiểu số an toàn (Tránh lỗi Jackson tự động convert sang Double khi Postman truyền đuôi .0)
        Long apartmentId = toLong(body.get("apartmentId"));
        Integer month = toInteger(body.get("month"));
        Integer year = toInteger(body.get("year"));

        if (apartmentId == null || month == null || year == null) {
            throw new RuntimeException("Lỗi: Mã căn hộ, tháng hoặc năm không hợp lệ hoặc bị trống!");
        }

        // 2. Kiểm tra chống trùng: Mỗi căn hộ chỉ có duy nhất 1 bản ghi điện nước mỗi tháng/năm
        List<UtilityMeter> existingMeters = utilityMeterRepository.findByApartmentIdAndMonthAndYear(apartmentId, month, year);
        if (!existingMeters.isEmpty()) {
            throw new RuntimeException("Lỗi: Căn hộ này đã được ghi nhận chỉ số điện nước cho tháng " + month + "/" + year + " rồi!");
        }

        // 3. Kiểm tra căn hộ đích tồn tại thực tế trên hệ thống
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Căn hộ không tồn tại trên hệ thống!"));

        // 4. Ép kiểu dữ liệu an toàn cho các chỉ số đo đạc sang Integer chuẩn Entity
        Integer oldElectricity = toInteger(body.get("oldElectricity"));
        Integer newElectricity = toInteger(body.get("newElectricity"));
        Integer oldWater = toInteger(body.get("oldWater"));
        Integer newWater = toInteger(body.get("newWater"));

        if (oldElectricity == null || newElectricity == null || oldWater == null || newWater == null) {
            throw new RuntimeException("Lỗi: Vui lòng nhập đầy đủ các chỉ số điện/nước cũ và mới!");
        }

        // 5. Kiểm tra logic vận hành nghiệp vụ (Số mới không được phép nhỏ hơn số cũ)
        if (newElectricity < oldElectricity) {
            throw new RuntimeException("Lỗi: Chỉ số điện mới phải lớn hơn hoặc bằng chỉ số điện cũ!");
        }
        if (newWater < oldWater) {
            throw new RuntimeException("Lỗi: Chỉ số nước mới phải lớn hơn hoặc bằng chỉ số nước cũ!");
        }

        // 6. Map dữ liệu vào đối tượng Entity và lưu xuống MySQL
        UtilityMeter meter = new UtilityMeter();
        meter.setMonth(month);
        meter.setYear(year);
        meter.setOldElectricity(oldElectricity);
        meter.setNewElectricity(newElectricity);
        meter.setOldWater(oldWater);
        meter.setNewWater(newWater);
        meter.setApartment(apartment);

        return utilityMeterRepository.save(meter);
    }

    // --- Bộ tiện ích bọc xử lý ép kiểu số thông minh (Type-safe & Null-safe Converter) ---
    private Integer toInteger(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).intValue();
        try { 
            return Double.valueOf(obj.toString()).intValue(); 
        } catch (Exception e) { 
            return null; 
        }
    }

    private Long toLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).longValue();
        try { 
            return Double.valueOf(obj.toString()).longValue(); 
        } catch (Exception e) { 
            return null; 
        }
    }
}