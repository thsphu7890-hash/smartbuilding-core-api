package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.UtilityMeter;
import edu.smartbuilding.core.entity.Apartment;
import edu.smartbuilding.core.repository.UtilityMeterRepository;
import edu.smartbuilding.core.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class UtilityMeterService {

    @Autowired
    private UtilityMeterRepository utilityMeterRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    public UtilityMeter record(Map<String, Object> body) {
        Long apartmentId = Long.valueOf(body.get("apartmentId").toString());
        Integer month = Integer.valueOf(body.get("month").toString());
        Integer year = Integer.valueOf(body.get("year").toString());

        utilityMeterRepository.findByApartmentIdAndMonthAndYear(apartmentId, month, year)
                .ifPresent(m -> { throw new RuntimeException("Căn hộ này đã ghi số tháng này rồi!"); });

        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new RuntimeException("Căn hộ không tồn tại!"));

        UtilityMeter meter = new UtilityMeter();
        meter.setMonth(month);
        meter.setYear(year);
        meter.setOldElectricity(Integer.valueOf(body.get("oldElectricity").toString()));
        meter.setNewElectricity(Integer.valueOf(body.get("newElectricity").toString()));
        meter.setOldWater(Integer.valueOf(body.get("oldWater").toString()));
        meter.setNewWater(Integer.valueOf(body.get("newWater").toString()));
        meter.setApartment(apartment);

        return utilityMeterRepository.save(meter);
    }
}