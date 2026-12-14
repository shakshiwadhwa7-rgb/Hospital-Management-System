package com.hospital.receptionist.service;

import com.hospital.receptionist.dto.ActiveDoctorResponseDTO;
import com.hospital.receptionist.dto.AppointmentRequestDTO;
import com.hospital.receptionist.dto.BillRequestDTO;
import com.hospital.receptionist.dto.BillResponseDTO;
import com.hospital.receptionist.dto.PatientRequestDTO;
import com.hospital.receptionist.dto.PatientResponseDTO;
import com.hospital.receptionist.dto.ScheduledAppointmentResponseDTO;

import java.util.List;

/** Declares the Receptionist business operations. */
public interface ReceptionistService {

    int registerPatient(PatientRequestDTO request);

    List<PatientResponseDTO> viewPatients(String keyword);

    String getPatientName(int patientId);

    List<ActiveDoctorResponseDTO> viewActiveDoctors();

    int bookAppointment(AppointmentRequestDTO request);

    List<ScheduledAppointmentResponseDTO> viewScheduledAppointments();

    boolean cancelAppointment(int appointmentId);

    double getUnbilledConsultation(int patientId);

    double getUnbilledMedicines(int patientId);

    int saveBill(BillRequestDTO request);

    List<BillResponseDTO> viewBills();

    boolean markBillPaid(int billId);
}
