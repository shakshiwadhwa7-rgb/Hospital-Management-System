package com.hospital.doctor.controller;

import com.hospital.doctor.dto.AppointmentResponseDTO;
import com.hospital.doctor.dto.MedicineStockResponseDTO;
import com.hospital.doctor.dto.PatientDetailsResponseDTO;
import com.hospital.doctor.dto.PrescriptionHistoryResponseDTO;
import com.hospital.doctor.dto.PrescriptionItemDTO;
import com.hospital.doctor.dto.PrescriptionRequestDTO;
import com.hospital.doctor.dto.VisitResponseDTO;
import com.hospital.doctor.service.DoctorService;
import com.hospital.doctor.service.DoctorServiceImpl;
import com.hospital.model.User;
import com.hospital.util.InputHelper;

import java.util.List;

/**
 * Doctor module: console menu + input. Only talks to DoctorService.
 */
public class DoctorController {

    private final DoctorService doctorService = new DoctorServiceImpl();

    public void show(User user) {

        int doctorId = doctorService.getDoctorId(user.getUserId());
        if (doctorId == -1) {
            System.out.println("Your doctor details are not added yet.");
            System.out.println("Please ask the Admin to add your specialization and fee (Admin option 4).");
            return;
        }

        while (true) {
            InputHelper.printHeader("DOCTOR MENU");
            System.out.println("1. View Today's Appointments");
            System.out.println("2. View All My Appointments");
            System.out.println("3. View Patient History");
            System.out.println("4. Write Prescription");
            System.out.println("5. Mark Appointment Completed");
            System.out.println("6. Logout");
            int choice = InputHelper.readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    InputHelper.printHeader("TODAY'S APPOINTMENTS");
                    printAppointments(doctorService.viewAppointments(doctorId, true));
                    break;
                case 2:
                    InputHelper.printHeader("ALL MY APPOINTMENTS");
                    printAppointments(doctorService.viewAppointments(doctorId, false));
                    break;
                case 3: viewPatientHistory(); break;
                case 4: writePrescription(doctorId); break;
                case 5: markCompleted(doctorId); break;
                case 6: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private void viewPatientHistory() {
        InputHelper.printHeader("PATIENT HISTORY");
        int patientId = InputHelper.readInt("Enter Patient ID: ");

        PatientDetailsResponseDTO details = doctorService.getPatientDetails(patientId);
        if (details == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        System.out.println("Name        : " + details.getName());
        System.out.println("Age/Gender  : " + details.getAge() + " / " + details.getGender());
        System.out.println("Blood group : " + details.getBloodGroup());
        System.out.println("Phone       : " + details.getPhone());

        System.out.println();
        System.out.println("--- Visits ---");
        List<VisitResponseDTO> visits = doctorService.getPatientVisits(patientId);
        if (visits.isEmpty()) {
            System.out.println("No visits yet.");
        } else {
            for (VisitResponseDTO v : visits) {
                System.out.printf("%-11s %-20s %-18s %-10s%n",
                        v.getAppointmentDate(), v.getDoctorName(),
                        v.getReason() == null ? "-" : v.getReason(), v.getStatus());
            }
        }

        System.out.println();
        System.out.println("--- Prescriptions ---");
        List<PrescriptionHistoryResponseDTO> prescriptions = doctorService.getPatientPrescriptions(patientId);
        if (prescriptions.isEmpty()) {
            System.out.println("No prescriptions yet.");
        } else {
            for (PrescriptionHistoryResponseDTO p : prescriptions) {
                System.out.println("#" + p.getPrescriptionId() + "  " + p.getCreatedOn() + "  [" + p.getStatus() + "]");
                System.out.println("   Diagnosis : " + p.getDiagnosis());
                System.out.println("   Medicines : " + (p.getMedicines() == null ? "-" : p.getMedicines()));
                System.out.println("   Notes     : " + (p.getNotes() == null ? "-" : p.getNotes()));
            }
        }
    }

    private void writePrescription(int doctorId) {
        InputHelper.printHeader("WRITE PRESCRIPTION");
        printAppointments(doctorService.viewAppointments(doctorId, false));

        int appointmentId = InputHelper.readInt("Enter Appointment ID (only SCHEDULED, 0 to cancel): ");
        if (appointmentId == 0) {
            return;
        }

        int patientId = doctorService.getScheduledAppointmentPatient(appointmentId, doctorId);
        if (patientId == -1) {
            System.out.println("This appointment is not yours or is not SCHEDULED.");
            return;
        }

        String diagnosis = InputHelper.readString("Diagnosis: ");
        String notes     = InputHelper.readString("Notes / advice: ");

        PrescriptionRequestDTO.Builder requestBuilder = new PrescriptionRequestDTO.Builder()
                .appointmentId(appointmentId)
                .patientId(patientId)
                .doctorId(doctorId)
                .diagnosis(diagnosis)
                .notes(notes);

        System.out.println();
        System.out.println("Add medicines (enter 0 as Medicine ID when done):");
        printMedicines(doctorService.viewMedicines());

        int itemCount = 0;
        while (true) {
            int medicineId = InputHelper.readInt("Medicine ID (0 = done): ");
            if (medicineId == 0) {
                break;
            }
            if (!doctorService.medicineExists(medicineId)) {
                System.out.println("No medicine with ID " + medicineId);
                continue;
            }
            int qty = InputHelper.readInt("Quantity: ");
            if (qty <= 0) {
                System.out.println("Quantity must be more than 0.");
                continue;
            }
            String dosage = InputHelper.readString("Dosage (e.g. 1-0-1 after food): ");
            requestBuilder.addItem(new PrescriptionItemDTO.Builder()
                    .medicineId(medicineId).quantity(qty).dosage(dosage).build());
            itemCount++;
            System.out.println("Added. Medicines so far: " + itemCount);
        }

        if (itemCount == 0) {
            System.out.println("No medicines added. Prescription NOT saved.");
            return;
        }

        if (doctorService.savePrescription(requestBuilder.build())) {
            System.out.println("Appointment marked COMPLETED. Pharmacist can now see this prescription.");
        } else {
            System.out.println("Prescription was NOT saved.");
        }
    }

    private void markCompleted(int doctorId) {
        InputHelper.printHeader("MARK APPOINTMENT COMPLETED");
        printAppointments(doctorService.viewAppointments(doctorId, false));

        int appointmentId = InputHelper.readInt("Enter Appointment ID (0 to cancel): ");
        if (appointmentId == 0) {
            return;
        }

        if (doctorService.markCompleted(appointmentId, doctorId)) {
            System.out.println("Appointment marked COMPLETED.");
        } else {
            System.out.println("Could not update. Check that the appointment is yours and SCHEDULED.");
        }
    }

    private void printAppointments(List<AppointmentResponseDTO> appointments) {
        System.out.printf("%-6s %-11s %-6s %-6s %-18s %-4s %-7s %-18s %-10s%n",
                "Appt", "Date", "Time", "Pt ID", "Patient", "Age", "Gender", "Reason", "Status");
        System.out.println("-".repeat(94));
        for (AppointmentResponseDTO a : appointments) {
            System.out.printf("%-6d %-11s %-6s %-6d %-18s %-4d %-7s %-18s %-10s%n",
                    a.getAppointmentId(), a.getAppointmentDate(), a.getAppointmentTime(),
                    a.getPatientId(), a.getPatientName(), a.getAge(), a.getGender(),
                    a.getReason() == null ? "-" : a.getReason(), a.getStatus());
        }
        System.out.println("-".repeat(94));
        System.out.println("Total: " + appointments.size());
    }

    private void printMedicines(List<MedicineStockResponseDTO> medicines) {
        System.out.printf("%-5s %-22s %-6s%n", "ID", "Medicine", "Stock");
        System.out.println("-".repeat(35));
        for (MedicineStockResponseDTO m : medicines) {
            System.out.printf("%-5d %-22s %-6d%n", m.getMedicineId(), m.getName(), m.getStockQty());
        }
        System.out.println("-".repeat(35));
    }
}
