package com.hospital.receptionist.controller;

import com.hospital.receptionist.dto.ActiveDoctorResponseDTO;
import com.hospital.receptionist.dto.AppointmentRequestDTO;
import com.hospital.receptionist.dto.BillRequestDTO;
import com.hospital.receptionist.dto.BillResponseDTO;
import com.hospital.receptionist.dto.PatientRequestDTO;
import com.hospital.receptionist.dto.PatientResponseDTO;
import com.hospital.receptionist.dto.ScheduledAppointmentResponseDTO;
import com.hospital.receptionist.service.ReceptionistService;
import com.hospital.receptionist.service.ReceptionistServiceImpl;
import com.hospital.model.User;
import com.hospital.util.InputHelper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Receptionist module: console menu + input. Only talks to ReceptionistService. */
public class ReceptionistController {

    private static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    private final ReceptionistService receptionistService = new ReceptionistServiceImpl();

    public void show(User user) {
        while (true) {
            InputHelper.printHeader("RECEPTIONIST MENU");
            System.out.println("1. Register New Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Search Patient");
            System.out.println("4. Book Appointment");
            System.out.println("5. Cancel Appointment");
            System.out.println("6. Generate Bill");
            System.out.println("7. View Bills / Mark Paid");
            System.out.println("8. Logout");
            int choice = InputHelper.readInt("Enter choice: ");

            switch (choice) {
                case 1: registerPatient(); break;
                case 2:
                    InputHelper.printHeader("ALL PATIENTS");
                    printPatients(receptionistService.viewPatients(null));
                    break;
                case 3: searchPatient(); break;
                case 4: bookAppointment(); break;
                case 5: cancelAppointment(); break;
                case 6: generateBill(); break;
                case 7: viewBills(); break;
                case 8: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private void registerPatient() {
        InputHelper.printHeader("REGISTER NEW PATIENT");

        String name = InputHelper.readString("Full name: ");
        int age = InputHelper.readInt("Age: ");

        System.out.println("Gender: 1. Male  2. Female  3. Other");
        String gender;
        switch (InputHelper.readInt("Enter gender (1-3): ")) {
            case 1: gender = "MALE"; break;
            case 2: gender = "FEMALE"; break;
            case 3: gender = "OTHER"; break;
            default:
                System.out.println("Invalid gender.");
                return;
        }

        String phone = InputHelper.readString("Phone (10 digits): ");
        String address = InputHelper.readString("Address / city: ");

        System.out.println("Blood group: 1.A+ 2.A- 3.B+ 4.B- 5.AB+ 6.AB- 7.O+ 8.O-");
        int bg = InputHelper.readInt("Enter blood group (1-8): ");
        if (bg < 1 || bg > 8) {
            System.out.println("Invalid blood group.");
            return;
        }

        PatientRequestDTO request = new PatientRequestDTO.Builder()
                .name(name)
                .age(age)
                .gender(gender)
                .phone(phone)
                .address(address)
                .bloodGroup(BLOOD_GROUPS[bg - 1])
                .build();

        int newId = receptionistService.registerPatient(request);
        if (newId != -1) {
            System.out.println("Patient registered! Patient ID: " + newId);
        } else {
            System.out.println("Patient was NOT registered.");
        }
    }

    private void searchPatient() {
        InputHelper.printHeader("SEARCH PATIENT");
        String keyword = InputHelper.readString("Enter name or phone (full or part): ");
        printPatients(receptionistService.viewPatients(keyword));
    }

    private void bookAppointment() {
        InputHelper.printHeader("BOOK APPOINTMENT");

        int patientId = InputHelper.readInt("Enter Patient ID: ");
        String name = receptionistService.getPatientName(patientId);
        if (name == null) {
            System.out.println("No patient with ID " + patientId + ". Register the patient first (option 1).");
            return;
        }
        System.out.println("Patient: " + name);

        System.out.println("Available doctors:");
        List<ActiveDoctorResponseDTO> doctors = receptionistService.viewActiveDoctors();
        printDoctors(doctors);
        if (doctors.isEmpty()) {
            System.out.println("No doctors available.");
            return;
        }
        int doctorId = InputHelper.readInt("Enter Doctor ID: ");

        LocalDate date;
        try {
            date = LocalDate.parse(InputHelper.readString("Date (YYYY-MM-DD, e.g. " + LocalDate.now() + "): "));
        } catch (DateTimeParseException e) {
            System.out.println("Wrong date format. Use YYYY-MM-DD.");
            return;
        }

        LocalTime time;
        try {
            time = LocalTime.parse(InputHelper.readString("Time (HH:MM, 24-hour, 09:00 to 20:00): "));
        } catch (DateTimeParseException e) {
            System.out.println("Wrong time format. Use HH:MM, e.g. 10:30 or 15:00.");
            return;
        }

        String reason = InputHelper.readString("Reason for visit: ");

        AppointmentRequestDTO request = new AppointmentRequestDTO.Builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .date(date)
                .time(time)
                .reason(reason)
                .build();

        int apptId = receptionistService.bookAppointment(request);
        if (apptId != -1) {
            System.out.println("Appointment booked! Appointment ID: " + apptId);
        } else {
            System.out.println("Appointment was NOT booked.");
        }
    }

    private void cancelAppointment() {
        InputHelper.printHeader("CANCEL APPOINTMENT");

        List<ScheduledAppointmentResponseDTO> appts = receptionistService.viewScheduledAppointments();
        printScheduledAppointments(appts);
        if (appts.isEmpty()) {
            System.out.println("There are no scheduled appointments.");
            return;
        }

        int apptId = InputHelper.readInt("Enter Appointment ID to cancel (0 to go back): ");
        if (apptId == 0) {
            return;
        }
        if (receptionistService.cancelAppointment(apptId)) {
            System.out.println("Appointment cancelled.");
        } else {
            System.out.println("Could not cancel. Check the ID (only SCHEDULED appointments can be cancelled).");
        }
    }

    private void generateBill() {
        InputHelper.printHeader("GENERATE BILL");

        int patientId = InputHelper.readInt("Enter Patient ID: ");
        String name = receptionistService.getPatientName(patientId);
        if (name == null) {
            System.out.println("No patient with ID " + patientId);
            return;
        }

        double consultation = receptionistService.getUnbilledConsultation(patientId);
        double medicine = receptionistService.getUnbilledMedicines(patientId);

        System.out.println("Patient: " + name);
        System.out.printf("Doctor fees (completed visits)  : Rs %.2f%n", consultation);
        System.out.printf("Medicines (given by pharmacist) : Rs %.2f%n", medicine);

        double room = InputHelper.readDouble("Room charge (from nurse at discharge, 0 if none): Rs ");
        boolean paid = InputHelper.readInt("Payment received now? 1. Yes  2. No : ") == 1;

        BillRequestDTO request = new BillRequestDTO.Builder()
                .patientId(patientId)
                .consultation(consultation)
                .medicine(medicine)
                .room(room)
                .paid(paid)
                .build();

        int billId = receptionistService.saveBill(request);
        if (billId == -1) {
            System.out.println("Bill was NOT saved.");
            return;
        }

        System.out.println();
        System.out.println("==========================================");
        System.out.println("           HOSPITAL BILL  #" + billId);
        System.out.println("==========================================");
        System.out.println("Patient : " + name + "  (ID " + patientId + ")");
        System.out.println("Date    : " + LocalDate.now());
        System.out.println("------------------------------------------");
        System.out.printf("Consultation charge     Rs %10.2f%n", consultation);
        System.out.printf("Medicine charge         Rs %10.2f%n", medicine);
        System.out.printf("Room charge             Rs %10.2f%n", room);
        System.out.println("------------------------------------------");
        System.out.printf("TOTAL                   Rs %10.2f%n", request.getTotal());
        System.out.println("Status  : " + (paid ? "PAID" : "UNPAID"));
        System.out.println("==========================================");
    }

    private void viewBills() {
        InputHelper.printHeader("ALL BILLS");

        List<BillResponseDTO> bills = receptionistService.viewBills();
        printBills(bills);
        if (bills.isEmpty()) {
            return;
        }

        int billId = InputHelper.readInt("Enter Bill ID to mark PAID (0 to go back): ");
        if (billId == 0) {
            return;
        }
        if (receptionistService.markBillPaid(billId)) {
            System.out.println("Bill #" + billId + " marked PAID.");
        } else {
            System.out.println("Could not update. Check the ID (bill may already be PAID).");
        }
    }

    private void printPatients(List<PatientResponseDTO> patients) {
        System.out.printf("%-6s %-18s %-4s %-7s %-12s %-6s %-14s %-11s%n",
                "Pt ID", "Name", "Age", "Gender", "Phone", "Blood", "Address", "Registered");
        System.out.println("-".repeat(84));
        for (PatientResponseDTO p : patients) {
            System.out.printf("%-6d %-18s %-4d %-7s %-12s %-6s %-14s %-11s%n",
                    p.getPatientId(), p.getName(), p.getAge(), p.getGender(), p.getPhone(),
                    p.getBloodGroup(), p.getAddress(), p.getRegisteredOn());
        }
        System.out.println("-".repeat(84));
        System.out.println("Patients found: " + patients.size());
    }

    private void printDoctors(List<ActiveDoctorResponseDTO> doctors) {
        System.out.printf("%-6s %-22s %-20s %-10s%n", "Doc ID", "Doctor", "Specialization", "Fee (Rs)");
        System.out.println("-".repeat(60));
        for (ActiveDoctorResponseDTO d : doctors) {
            System.out.printf("%-6d %-22s %-20s %-10.2f%n",
                    d.getDoctorId(), d.getFullName(), d.getSpecialization(), d.getConsultationFee());
        }
        System.out.println("-".repeat(60));
    }

    private void printScheduledAppointments(List<ScheduledAppointmentResponseDTO> appts) {
        if (appts.isEmpty()) {
            return;
        }
        System.out.printf("%-6s %-11s %-6s %-18s %-20s %-16s%n",
                "Appt", "Date", "Time", "Patient", "Doctor", "Reason");
        System.out.println("-".repeat(80));
        for (ScheduledAppointmentResponseDTO a : appts) {
            System.out.printf("%-6d %-11s %-6s %-18s %-20s %-16s%n",
                    a.getAppointmentId(), a.getAppointmentDate(), a.getAppointmentTime(),
                    a.getPatientName(), a.getDoctorName(),
                    a.getReason() == null ? "-" : a.getReason());
        }
    }

    private void printBills(List<BillResponseDTO> bills) {
        System.out.printf("%-5s %-11s %-18s %-9s %-9s %-9s %-10s %-7s%n",
                "Bill", "Date", "Patient", "Doctor", "Medicine", "Room", "Total", "Status");
        System.out.println("-".repeat(84));
        for (BillResponseDTO b : bills) {
            System.out.printf("%-5d %-11s %-18s %-9.2f %-9.2f %-9.2f %-10.2f %-7s%n",
                    b.getBillId(), b.getBillDate(), b.getPatientName(), b.getConsultationCharge(),
                    b.getMedicineCharge(), b.getRoomCharge(), b.getTotalAmount(), b.getPaymentStatus());
        }
        System.out.println("-".repeat(84));
        System.out.println("Total bills: " + bills.size());
    }
}
