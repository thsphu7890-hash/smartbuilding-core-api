package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.*;
import edu.smartbuilding.core.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    @Autowired
    private UtilityMeterRepository utilityMeterRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    public List<Invoice> getAll() {
        return invoiceRepository.findAll();
    }

    public List<Invoice> getByApartment(Long apartmentId) {
        return invoiceRepository.findByApartmentId(apartmentId);
    }

    @Transactional
    public void generateMonthlyInvoices(Integer month, Integer year) {
        List<Apartment> apartments = apartmentRepository.findAll();

        for (Apartment apartment : apartments) {
            Double servicePrice = apartment.getBlock().getServicePrice();
            Double managementFee = apartment.getArea() * servicePrice;

            UtilityMeter meter = utilityMeterRepository.findByApartmentIdAndMonthAndYear(apartment.getId(), month, year)
                    .orElse(null);

            Double electricityFee = 0.0;
            Double waterFee = 0.0;

            if (meter != null) {
                int electricityUsed = meter.getNewElectricity() - meter.getOldElectricity();
                int waterUsed = meter.getNewWater() - meter.getOldWater();
                electricityFee = electricityUsed * 2500.0;
                waterFee = waterUsed * 10000.0;
            }

            List<Vehicle> approvedVehicles = vehicleRepository.findByApartmentIdAndStatus(apartment.getId(), "APPROVED");
            Double vehicleFee = 0.0;
            for (Vehicle vehicle : approvedVehicles) {
                if ("CAR".equalsIgnoreCase(vehicle.getType())) {
                    vehicleFee += 1200000.0;
                } else if ("MOTORBIKE".equalsIgnoreCase(vehicle.getType())) {
                    vehicleFee += 150000.0;
                }
            }

            Double totalAmount = managementFee + electricityFee + waterFee + vehicleFee;

            Invoice invoice = new Invoice();
            invoice.setMonth(month);
            invoice.setYear(year);
            invoice.setManagementFee(managementFee);
            invoice.setElectricityFee(electricityFee);
            invoice.setWaterFee(waterFee);
            invoice.setVehicleFee(vehicleFee);
            invoice.setTotalAmount(totalAmount);
            invoice.setStatus("UNPAID");
            invoice.setApartment(apartment);

            invoiceRepository.save(invoice);
        }
    }

    public Invoice pay(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn!"));
        invoice.setStatus("PAID");
        invoice.setPaymentDate(java.time.LocalDateTime.now());
        return invoiceRepository.save(invoice);
    }
}