package com.hospital.receptionist.service;

import com.hospital.receptionist.dao.ReceptionistDAO;
import com.hospital.receptionist.dao.ReceptionistDAOImpl;
import com.hospital.receptionist.dto.ActiveDoctorResponseDTO;
import com.hospital.receptionist.dto.AppointmentRequestDTO;
import com.hospital.receptionist.dto.BillRequestDTO;
import com.hospital.receptionist.dto.BillResponseDTO;
import com.hospital.receptionist.dto.PatientRequestDTO;
import com.hospital.receptionist.dto.PatientResponseDTO;
import com.hospital.receptionist.dto.ScheduledAppointmentResponseDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/** Business rules for the Receptionist module. No SQL/JDBC here. */
public class ReceptionistServiceImpl implements ReceptionistService {

    private static final Set<String> ALLOWED_GENDERS = Set.of("MALE", "FEMALE", "OTHER");
    private static final LocalTime OPD_OPEN = LocalTime.of(9, 0);
    private static final LocalTime OPD_CLOSE = LocalTime.of(20, 0);

    private final ReceptionistDAO receptionistDAO = new ReceptionistDAOImpl();

    @Override
    public int registerPatient(PatientRequestDTO request) {
        if (request.getAge() < 0 || request.getAge() > 120) {
            System.out.println("Age must be between 0 and 120.");
            return -1;
        }
        if (!ALLOWED_GENDERS.contains(request.getGender())) {
            System.out.println("Gender must be one of " + ALLOWED_GENDERS + ".");
            return -1;
        }
        if (!request.getPhone().matches("\\d{10}")) {
            System.out.println("Phone number must be exactly 10 digits.");
            return -1;
        }
        return receptionistDAO.registerPatient(request.getName(), request.getAge(),
                request.getGender(), request.getPhone(), request.getAddress(), request.getBloodGroup());
    }

    @Override
    public List<PatientResponseDTO> viewPatients(String keyword) {
        return receptionistDAO.viewPatients(keyword);
    }

    @Override
    public String getPatientName(int patientId) {
        return receptionistDAO.getPatientName(patientId);
    }

    @Override
    public List<ActiveDoctorResponseDTO> viewActiveDoctors() {
        return receptionistDAO.viewActiveDoctors();
    }

    @Override
    public int bookAppointment(AppointmentRequestDTO request) {
        if (request.getDate().isBefore(LocalDate.now())) {
            System.out.println("Date cannot be in the past.");
            return -1;
        }
        if (request.getTime().isBefore(OPD_OPEN) || request.getTime().isAfter(OPD_CLOSE)) {
            System.out.println("Hospital OPD timing is 09:00 to 20:00.");
            return -1;
        }
        if (!receptionistDAO.isActiveDoctor(request.getDoctorId())) {
            System.out.println("Invalid Doctor ID.");
            return -1;
        }
        if (receptionistDAO.isSlotTaken(request.getDoctorId(), request.getDate(), request.getTime())) {
            System.out.println("This doctor already has an appointment at that time. Choose another time.");
            return -1;
        }
        return receptionistDAO.bookAppointment(request.getPatientId(), request.getDoctorId(),
                request.getDate(), request.getTime(), request.getReason());
    }

    @Override
    public List<ScheduledAppointmentResponseDTO> viewScheduledAppointments() {
        return receptionistDAO.viewScheduledAppointments();
    }

    @Override
    public boolean cancelAppointment(int appointmentId) {
        return receptionistDAO.cancelAppointment(appointmentId);
    }

    @Override
    public double getUnbilledConsultation(int patientId) {
        return receptionistDAO.getUnbilledConsultation(patientId);
    }

    @Override
    public double getUnbilledMedicines(int patientId) {
        return receptionistDAO.getUnbilledMedicines(patientId);
    }

    @Override
    public int saveBill(BillRequestDTO request) {
        if (request.getTotal() == 0) {
            System.out.println("Nothing to bill for this patient.");
            return -1;
        }
        return receptionistDAO.saveBill(request.getPatientId(), request.getConsultation(),
                request.getMedicine(), request.getRoom(), request.isPaid());
    }

    @Override
    public List<BillResponseDTO> viewBills() {
        return receptionistDAO.viewBills();
    }

    @Override
    public boolean markBillPaid(int billId) {
        return receptionistDAO.markBillPaid(billId);
    }
}
