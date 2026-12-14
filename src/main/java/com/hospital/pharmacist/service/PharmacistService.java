package com.hospital.pharmacist.service;

import com.hospital.pharmacist.dto.MedicineRequestDTO;
import com.hospital.pharmacist.dto.MedicineResponseDTO;
import com.hospital.pharmacist.dto.PendingPrescriptionResponseDTO;
import com.hospital.pharmacist.dto.PrescriptionCheckResponseDTO;

import java.util.List;

/** Declares the Pharmacist business operations. */
public interface PharmacistService {

    List<PendingPrescriptionResponseDTO> viewPendingPrescriptions();

    PrescriptionCheckResponseDTO checkPrescription(int prescriptionId);

    boolean dispense(int prescriptionId);

    int addMedicine(MedicineRequestDTO request);

    boolean addStock(int medicineId, int quantity);

    List<MedicineResponseDTO> viewMedicines(boolean onlyAlerts);

    int getLowStockLimit();

    int getExpiryAlertDays();
}
