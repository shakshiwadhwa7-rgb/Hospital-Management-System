package com.hospital.receptionist.dao;

import com.hospital.receptionist.dto.ActiveDoctorResponseDTO;
import com.hospital.receptionist.dto.PatientResponseDTO;
import com.hospital.receptionist.dto.ScheduledAppointmentResponseDTO;
import com.hospital.receptionist.dto.BillResponseDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Declares WHAT database operations the Receptionist module supports. */
public interface ReceptionistDAO {

    int registerPatient(String name, int age, String gender, String phone, String address, String bloodGroup);

    List<PatientResponseDTO> viewPatients(String keyword);

    String getPatientName(int patientId);

    List<ActiveDoctorResponseDTO> viewActiveDoctors();

    boolean isActiveDoctor(int doctorId);

    boolean isSlotTaken(int doctorId, LocalDate date, LocalTime time);

    int bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time, String reason);

    List<ScheduledAppointmentResponseDTO> viewScheduledAppointments();

    boolean cancelAppointment(int appointmentId);

    double getUnbilledConsultation(int patientId);

    double getUnbilledMedicines(int patientId);

    int saveBill(int patientId, double consultation, double medicine, double room, boolean paid);

    List<BillResponseDTO> viewBills();

    boolean markBillPaid(int billId);
}
