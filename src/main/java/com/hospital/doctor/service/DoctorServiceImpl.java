package com.hospital.doctor.service;

import com.hospital.doctor.dao.DoctorDAO;
import com.hospital.doctor.dao.DoctorDAOImpl;
import com.hospital.doctor.dto.AppointmentResponseDTO;
import com.hospital.doctor.dto.MedicineStockResponseDTO;
import com.hospital.doctor.dto.PatientDetailsResponseDTO;
import com.hospital.doctor.dto.PrescriptionHistoryResponseDTO;
import com.hospital.doctor.dto.PrescriptionRequestDTO;
import com.hospital.doctor.dto.VisitResponseDTO;

import java.util.List;

/** Business rules for the Doctor module. No SQL/JDBC here. */
public class DoctorServiceImpl implements DoctorService {

    private final DoctorDAO doctorDAO = new DoctorDAOImpl();

    @Override
    public int getDoctorId(int userId) {
        return doctorDAO.getDoctorId(userId);
    }

    @Override
    public List<AppointmentResponseDTO> viewAppointments(int doctorId, boolean todayOnly) {
        return doctorDAO.viewAppointments(doctorId, todayOnly);
    }

    @Override
    public PatientDetailsResponseDTO getPatientDetails(int patientId) {
        return doctorDAO.getPatientDetails(patientId);
    }

    @Override
    public List<VisitResponseDTO> getPatientVisits(int patientId) {
        return doctorDAO.getPatientVisits(patientId);
    }

    @Override
    public List<PrescriptionHistoryResponseDTO> getPatientPrescriptions(int patientId) {
        return doctorDAO.getPatientPrescriptions(patientId);
    }

    @Override
    public int getScheduledAppointmentPatient(int appointmentId, int doctorId) {
        return doctorDAO.getScheduledAppointmentPatient(appointmentId, doctorId);
    }

    @Override
    public List<MedicineStockResponseDTO> viewMedicines() {
        return doctorDAO.viewMedicines();
    }

    @Override
    public boolean medicineExists(int medicineId) {
        return doctorDAO.medicineExists(medicineId);
    }

    @Override
    public boolean savePrescription(PrescriptionRequestDTO request) {
        // Business validation: every medicine ID in the request must really
        // exist before we attempt to save (keeps a bad ID from reaching JDBC).
        for (var item : request.getItems()) {
            if (!doctorDAO.medicineExists(item.getMedicineId())) {
                System.out.println("No medicine with ID " + item.getMedicineId());
                return false;
            }
        }
        return doctorDAO.savePrescription(request);
    }

    @Override
    public boolean markCompleted(int appointmentId, int doctorId) {
        return doctorDAO.markCompleted(appointmentId, doctorId);
    }
}
