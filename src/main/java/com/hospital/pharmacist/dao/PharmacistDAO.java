package com.hospital.pharmacist.dao;

import com.hospital.pharmacist.dto.MedicineResponseDTO;
import com.hospital.pharmacist.dto.PendingPrescriptionResponseDTO;
import com.hospital.pharmacist.dto.PrescriptionCheckResponseDTO;

import java.time.LocalDate;
import java.util.List;

/** Declares WHAT database operations the Pharmacist module supports. */
public interface PharmacistDAO {

    List<PendingPrescriptionResponseDTO> viewPendingPrescriptions();

    PrescriptionCheckResponseDTO checkPrescription(int prescriptionId);

    boolean dispense(int prescriptionId);

    int addMedicine(String name, String manufacturer, double price, int stock, LocalDate expiry);

    boolean addStock(int medicineId, int quantity);

    List<MedicineResponseDTO> viewMedicines(boolean onlyAlerts);
}
