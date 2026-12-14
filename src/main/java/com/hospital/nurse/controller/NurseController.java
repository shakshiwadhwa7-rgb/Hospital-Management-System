package com.hospital.nurse.controller;

import com.hospital.nurse.dto.BedResponseDTO;
import com.hospital.nurse.dto.DischargeResponseDTO;
import com.hospital.nurse.dto.VitalsRequestDTO;
import com.hospital.nurse.dto.VitalsResponseDTO;
import com.hospital.nurse.service.NurseService;
import com.hospital.nurse.service.NurseServiceImpl;
import com.hospital.model.User;
import com.hospital.util.InputHelper;

import java.util.List;

/** Nurse module: console menu + input. Only talks to NurseService. */
public class NurseController {

    private final NurseService nurseService = new NurseServiceImpl();

    public void show(User user) {
        while (true) {
            InputHelper.printHeader("NURSE MENU");
            System.out.println("1. View All Beds");
            System.out.println("2. Allot Bed to Patient");
            System.out.println("3. Discharge Patient");
            System.out.println("4. Record Patient Vitals");
            System.out.println("5. View Patient Vitals");
            System.out.println("6. Logout");
            int choice = InputHelper.readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    InputHelper.printHeader("ALL BEDS");
                    printBeds(nurseService.viewBeds(false));
                    break;
                case 2: allotBed(); break;
                case 3: discharge(); break;
                case 4: recordVitals(user); break;
                case 5: viewVitals(); break;
                case 6: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private void allotBed() {
        InputHelper.printHeader("ALLOT BED");

        int patientId = InputHelper.readInt("Enter Patient ID: ");
        String name = nurseService.getPatientName(patientId);
        if (name == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        if (nurseService.patientHasBed(patientId)) {
            System.out.println(name + " already has a bed.");
            return;
        }
        System.out.println("Patient: " + name);

        System.out.println("Free beds:");
        List<BedResponseDTO> free = nurseService.viewBeds(true);
        printBeds(free);
        if (free.isEmpty()) {
            System.out.println("Sorry, no free beds available.");
            return;
        }

        int bedId = InputHelper.readInt("Enter Bed ID to allot: ");
        if (nurseService.allotBed(bedId, patientId)) {
            System.out.println("Bed allotted to " + name + ".");
        } else {
            System.out.println("Could not allot. Check that the Bed ID is in the free list.");
        }
    }

    private void discharge() {
        InputHelper.printHeader("DISCHARGE PATIENT");

        List<BedResponseDTO> occupied = nurseService.viewOccupiedBeds();
        printOccupiedBeds(occupied);
        if (occupied.isEmpty()) {
            System.out.println("No patients are admitted right now.");
            return;
        }

        int bedId = InputHelper.readInt("Enter Bed ID to discharge (0 to cancel): ");
        if (bedId == 0) {
            return;
        }

        DischargeResponseDTO result = nurseService.dischargePatient(bedId);
        if (result == null) {
            System.out.println("This bed is not occupied or the ID is wrong.");
            return;
        }
        System.out.println(result.getPatientName() + " discharged.");
        System.out.printf("Stayed %d day(s) x Rs %.2f = Room charge Rs %.2f%n",
                result.getDays(), result.getChargePerDay(), result.getTotalCharge());
        System.out.println("Please inform the Receptionist to add this room charge to the bill.");
    }

    private void recordVitals(User nurse) {
        InputHelper.printHeader("RECORD VITALS");

        int patientId = InputHelper.readInt("Enter Patient ID: ");
        String name = nurseService.getPatientName(patientId);
        if (name == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        System.out.println("Patient: " + name);

        String bp = InputHelper.readString("Blood pressure (e.g. 120/80): ");
        double temperature = InputHelper.readDouble("Temperature in F (e.g. 98.6): ");
        int pulse = InputHelper.readInt("Pulse (beats per minute): ");

        VitalsRequestDTO request = new VitalsRequestDTO.Builder()
                .patientId(patientId)
                .nurseUserId(nurse.getUserId())
                .bp(bp)
                .temperature(temperature)
                .pulse(pulse)
                .build();

        if (nurseService.recordVitals(request)) {
            System.out.println("Vitals saved for " + name + ".");
        } else {
            System.out.println("Vitals were NOT saved.");
        }
    }

    private void viewVitals() {
        InputHelper.printHeader("PATIENT VITALS");

        int patientId = InputHelper.readInt("Enter Patient ID: ");
        String name = nurseService.getPatientName(patientId);
        if (name == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        System.out.println("Patient: " + name);

        List<VitalsResponseDTO> vitals = nurseService.viewVitals(patientId);
        System.out.printf("%-20s %-8s %-11s %-6s %-18s%n",
                "Recorded at", "BP", "Temp (F)", "Pulse", "Nurse");
        System.out.println("-".repeat(66));
        for (VitalsResponseDTO v : vitals) {
            System.out.printf("%-20s %-8s %-11.1f %-6d %-18s%n",
                    v.getRecordedAt(), v.getBp(), v.getTemperature(), v.getPulse(), v.getNurseName());
        }
        System.out.println("-".repeat(66));
        if (vitals.isEmpty()) {
            System.out.println("No vitals recorded yet for this patient.");
        }
    }

    private void printBeds(List<BedResponseDTO> beds) {
        System.out.printf("%-6s %-9s %-6s %-10s %-9s %-18s %-11s%n",
                "Bed ID", "Ward", "Bed", "Rs/day", "Status", "Patient", "Admitted");
        System.out.println("-".repeat(75));
        for (BedResponseDTO b : beds) {
            System.out.printf("%-6d %-9s %-6s %-10.2f %-9s %-18s %-11s%n",
                    b.getBedId(), b.getWardName(), b.getBedNumber(), b.getChargePerDay(),
                    b.isOccupied() ? "Occupied" : "Free",
                    b.isOccupied() ? b.getPatientName() : "-",
                    b.isOccupied() ? String.valueOf(b.getAdmittedOn()) : "-");
        }
        System.out.println("-".repeat(75));
        System.out.println("Beds shown: " + beds.size());
    }

    private void printOccupiedBeds(List<BedResponseDTO> beds) {
        if (beds.isEmpty()) {
            return;
        }
        System.out.printf("%-6s %-9s %-6s %-6s %-18s %-11s%n",
                "Bed ID", "Ward", "Bed", "Pt ID", "Patient", "Admitted");
        System.out.println("-".repeat(60));
        for (BedResponseDTO b : beds) {
            System.out.printf("%-6d %-9s %-6s %-6d %-18s %-11s%n",
                    b.getBedId(), b.getWardName(), b.getBedNumber(), b.getPatientId(),
                    b.getPatientName(), b.getAdmittedOn());
        }
    }
}
