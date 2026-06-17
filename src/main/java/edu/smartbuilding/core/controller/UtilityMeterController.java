package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.entity.ResidentProfile;
import edu.smartbuilding.core.entity.UtilityMeter;
import edu.smartbuilding.core.service.UtilityMeterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/admin") // Định tuyến gốc chuẩn hệ quản trị Ban Quản Lý
public class UtilityMeterController {

    @Autowired
    private UtilityMeterService utilityMeterService;

    /**
     * POST /api/admin/utility-meters
     * Ghi nhận và lưu trữ chỉ số công tơ điện nước đầu/cuối kỳ theo đúng tài liệu đặc tả
     */
    @PostMapping("/utility-meters")
    public ResponseEntity<?> recordMeter(@RequestBody Map<String, Object> body) {
        try {
            UtilityMeter savedMeter = utilityMeterService.saveMeterReading(body);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToResponseMap(savedMeter));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Lỗi hệ thống: " + e.getMessage()));
        }
    }

    /**
     * GET /api/admin/utility-meters
     * Lấy danh sách lịch sử chỉ số công tơ toàn bộ chung cư
     */
    @GetMapping("/utility-meters")
    public ResponseEntity<?> getAllMeters() {
        try {
            List<UtilityMeter> meters = utilityMeterService.getAll();
            List<Map<String, Object>> response = new ArrayList<>();
            for (UtilityMeter m : meters) {
                response.add(convertToResponseMap(m));
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Định dạng cấu trúc phẳng JSON trả về Client mượt mà
     */
    private Map<String, Object> convertToResponseMap(UtilityMeter meter) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", meter.getId());
        map.put("month", meter.getMonth());
        map.put("year", meter.getYear());
        
        int oldElec = meter.getOldElectricity() != null ? meter.getOldElectricity() : 0;
        int newElec = meter.getNewElectricity() != null ? meter.getNewElectricity() : 0;
        int oldWater = meter.getOldWater() != null ? meter.getOldWater() : 0;
        int newWater = meter.getNewWater() != null ? meter.getNewWater() : 0;

        map.put("oldElectricity", oldElec);
        map.put("newElectricity", newElec);
        map.put("useElectricity", newElec - oldElec);
        map.put("oldWater", oldWater);
        map.put("newWater", newWater);
        map.put("useWater", newWater - oldWater);

        Apartment apartment = meter.getApartment();
        if (apartment != null) {
            map.put("apartmentId", apartment.getId());
            map.put("roomNumber", apartment.getRoomNumber());
            map.put("floor", apartment.getFloor());
            map.put("blockName", apartment.getBlock() != null ? apartment.getBlock().getName() : "N/A");

            String ownerName = "Chưa có chủ hộ";
            if (apartment.getResidents() != null) {
                for (ResidentProfile resident : apartment.getResidents()) {
                    if (Boolean.TRUE.equals(resident.getIsOwner())) {
                        ownerName = resident.getFullName();
                        break;
                    }
                }
            }
            map.put("ownerName", ownerName);
        }
        return map;
    }
}