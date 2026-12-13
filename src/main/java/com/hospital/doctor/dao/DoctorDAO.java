package com.hospital.doctor.dao;

import com.hospital.doctor.dto.AppointmentResponseDTO;
import com.hospital.doctor.dto.MedicineStockResponseDTO;
import com.hospital.doctor.dto.PatientDetailsResponseDTO;
import com.hospital.doctor.dto.PrescriptionHistoryResponseDTO;
import com.hospital.doctor.dto.PrescriptionRequestDTO;
import com.hospital.doctor.dto.VisitResponseDTO;

import java.util.List;

/** Declares WHAT database operations the Doctor module supports. */
public interface DoctorDAO {

    int getDoctorId(int userId);

    List<AppointmentResponseDTO> viewAppointments(int doctorId, boolean todayOnly);

    PatientDetailsResponseDTO getPatientDetails(int patientId);

    List<VisitResponseDTO> getPatientVisits(int patientId);

    List<PrescriptionHistoryResponseDTO> getPatientPrescriptions(int patientId);

    int getScheduledAppointmentPatient(int appointmentId, int doctorId);

    List<MedicineStockResponseDTO> viewMedicines();

    boolean medicineExists(int medicineId);

    boolean savePrescription(PrescriptionRequestDTO request);

    boolean markCompleted(int appointmentId, int doctorId);
}
