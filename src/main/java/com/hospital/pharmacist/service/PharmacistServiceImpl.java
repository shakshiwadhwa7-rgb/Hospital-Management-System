package com.hospital.pharmacist.service;

import com.hospital.pharmacist.dao.PharmacistDAO;
import com.hospital.pharmacist.dao.PharmacistDAOImpl;
import com.hospital.pharmacist.dto.MedicineRequestDTO;
import com.hospital.pharmacist.dto.MedicineResponseDTO;
import com.hospital.pharmacist.dto.PendingPrescriptionResponseDTO;
import com.hospital.pharmacist.dto.PrescriptionCheckResponseDTO;

import java.time.LocalDate;
import java.util.List;

/** Business rules for the Pharmacist module. No SQL/JDBC here. */
public class PharmacistServiceImpl implements PharmacistService {

    private final PharmacistDAO pharmacistDAO = new PharmacistDAOImpl();

    @Override
    public List<PendingPrescriptionResponseDTO> viewPendingPrescriptions() {
        return pharmacistDAO.viewPendingPrescriptions();
    }

    @Override
    public PrescriptionCheckResponseDTO checkPrescription(int prescriptionId) {
        return pharmacistDAO.checkPrescription(prescriptionId);
    }

    @Override
    public boolean dispense(int prescriptionId) {
        return pharmacistDAO.dispense(prescriptionId);
    }

    @Override
    public int addMedicine(MedicineRequestDTO request) {
        if (request.getPrice() <= 0) {
            System.out.println("Price must be more than 0.");
            return -1;
        }
        if (request.getStock() < 0) {
            System.out.println("Stock cannot be negative.");
            return -1;
        }
        if (!request.getExpiry().isAfter(LocalDate.now())) {
            System.out.println("Cannot add a medicine that is already expired.");
            return -1;
        }
        return pharmacistDAO.addMedicine(request.getName(), request.getManufacturer(),
                request.getPrice(), request.getStock(), request.getExpiry());
    }

    @Override
    public boolean addStock(int medicineId, int quantity) {
        if (quantity <= 0) {
            System.out.println("Quantity must be more than 0.");
            return false;
        }
        return pharmacistDAO.addStock(medicineId, quantity);
    }

    @Override
    public List<MedicineResponseDTO> viewMedicines(boolean onlyAlerts) {
        return pharmacistDAO.viewMedicines(onlyAlerts);
    }

    @Override
    public int getLowStockLimit() {
        return PharmacistDAOImpl.LOW_STOCK_LIMIT;
    }

    @Override
    public int getExpiryAlertDays() {
        return PharmacistDAOImpl.EXPIRY_ALERT_DAYS;
    }
}
