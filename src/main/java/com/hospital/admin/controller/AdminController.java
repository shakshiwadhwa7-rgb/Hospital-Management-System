package com.hospital.admin.controller;

import com.hospital.admin.dto.DoctorDetailsRequestDTO;
import com.hospital.admin.dto.DoctorResponseDTO;
import com.hospital.admin.dto.HospitalSummaryResponseDTO;
import com.hospital.admin.dto.StaffRequestDTO;
import com.hospital.admin.dto.StaffResponseDTO;
import com.hospital.admin.service.AdminService;
import com.hospital.admin.service.AdminServiceImpl;
import com.hospital.model.User;
import com.hospital.util.InputHelper;

import java.util.List;

/**
 * Admin module: shows the console menu, reads input with Scanner, builds
 * DTOs with their Builders, calls the Service layer, and prints the
 * results. Contains NO SQL, NO JDBC code, and never calls AdminDAO
 * directly - only AdminService.
 */
public class AdminController {

    private final AdminService adminService = new AdminServiceImpl();

    public void show(User user) {
        while (true) {
            InputHelper.printHeader("ADMIN MENU");
            System.out.println("1. Add Staff Account");
            System.out.println("2. View All Staff");
            System.out.println("3. Deactivate Staff Account");
            System.out.println("4. Add Doctor Details");
            System.out.println("5. View All Doctors");
            System.out.println("6. View Hospital Summary");
            System.out.println("7. Logout");
            int choice = InputHelper.readInt("Enter choice: ");

            switch (choice) {
                case 1: addStaff(); break;
                case 2:
                    InputHelper.printHeader("ALL STAFF");
                    printStaff(adminService.viewAllStaff());
                    break;
                case 3: deactivateStaff(); break;
                case 4: addDoctorDetails(); break;
                case 5:
                    InputHelper.printHeader("ALL DOCTORS");
                    printDoctors(adminService.viewAllDoctors());
                    break;
                case 6:
                    InputHelper.printHeader("HOSPITAL SUMMARY");
                    printSummary(adminService.viewHospitalSummary());
                    break;
                case 7: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    // 1. Collect input -> 2. Build DTO (Builder) -> 3. Call Service -> 4. Show result
    private void addStaff() {
        InputHelper.printHeader("ADD STAFF ACCOUNT");

        String fullName = InputHelper.readString("Full name: ");
        String username = InputHelper.readString("Username: ");
        String password = InputHelper.readString("Password: ");
        String phone    = InputHelper.readString("Phone: ");

        System.out.println("Select role:");
        System.out.println("1. Doctor");
        System.out.println("2. Nurse");
        System.out.println("3. Receptionist");
        System.out.println("4. Pharmacist");

        String role = null;
        while (role == null) {
            int r = InputHelper.readInt("Enter role (1-4): ");
            switch (r) {
                case 1: role = "DOCTOR"; break;
                case 2: role = "NURSE"; break;
                case 3: role = "RECEPTIONIST"; break;
                case 4: role = "PHARMACIST"; break;
                default: System.out.println("Please enter a number from 1 to 4.");
            }
        }

        StaffRequestDTO request = new StaffRequestDTO.Builder()
                .fullName(fullName)
                .username(username)
                .password(password)
                .phone(phone)
                .role(role)
                .build();

        int newUserId = adminService.addStaff(request);

        if (newUserId > 0) {
            System.out.println("Staff account created for " + fullName + " (" + role + ").");

            // If role is DOCTOR, immediately ask for specialization & fee
            // so the doctor row also gets inserted right now — no second step needed.
            if (role.equals("DOCTOR")) {
                System.out.println("\n--- Now enter doctor details ---");
                String specialization = InputHelper.readString("Specialization (e.g. Cardiologist): ");
                double fee = InputHelper.readDouble("Consultation fee (Rs): ");

                DoctorDetailsRequestDTO detailsReq = new DoctorDetailsRequestDTO.Builder()
                        .userId(newUserId)
                        .specialization(specialization)
                        .consultationFee(fee)
                        .build();

                if (adminService.addDoctorDetails(detailsReq)) {
                    System.out.println("Doctor details saved. " + fullName + " is now fully registered as a doctor.");
                } else {
                    System.out.println("Warning: Account created but doctor details failed. Use option 4 to retry.");
                }
            }
        } else {
            System.out.println("Staff account was NOT created.");
        }
    }

    private void deactivateStaff() {
        InputHelper.printHeader("DEACTIVATE STAFF ACCOUNT");
        printStaff(adminService.viewAllStaff());

        int userId = InputHelper.readInt("Enter User ID to deactivate (0 to cancel): ");
        if (userId == 0) {
            return;
        }

        if (adminService.deactivateStaff(userId)) {
            System.out.println("Account deactivated. This user can no longer log in.");
        } else {
            System.out.println("Could not deactivate. Check the ID (admin or already inactive accounts can't be deactivated).");
        }
    }

    private void addDoctorDetails() {
        InputHelper.printHeader("ADD DOCTOR DETAILS");

        List<StaffResponseDTO> pending = adminService.viewDoctorsWithoutDetails();
        if (pending.isEmpty()) {
            System.out.println("All doctors already have their details. Add a new doctor with option 1 first.");
            return;
        }
        System.out.printf("%-8s %-12s %-22s%n", "User ID", "Username", "Full Name");
        System.out.println("-".repeat(44));
        for (StaffResponseDTO s : pending) {
            System.out.printf("%-8d %-12s %-22s%n", s.getUserId(), s.getUsername(), s.getFullName());
        }

        int userId = InputHelper.readInt("Enter User ID of the doctor: ");
        String specialization = InputHelper.readString("Specialization (e.g. Cardiologist): ");
        double fee = InputHelper.readDouble("Consultation fee (Rs): ");

        DoctorDetailsRequestDTO request = new DoctorDetailsRequestDTO.Builder()
                .userId(userId)
                .specialization(specialization)
                .consultationFee(fee)
                .build();

        if (adminService.addDoctorDetails(request)) {
            System.out.println("Doctor details saved.");
        } else {
            System.out.println("Doctor details were NOT saved.");
        }
    }

    private void printStaff(List<StaffResponseDTO> staff) {
        System.out.printf("%-4s %-12s %-14s %-22s %-12s %-8s%n",
                "ID", "Username", "Role", "Full Name", "Phone", "Status");
        System.out.println("-".repeat(76));
        for (StaffResponseDTO s : staff) {
            System.out.printf("%-4d %-12s %-14s %-22s %-12s %-8s%n",
                    s.getUserId(), s.getUsername(), s.getRole(), s.getFullName(),
                    s.getPhone() == null ? "-" : s.getPhone(),
                    s.isActive() ? "Active" : "Inactive");
        }
        System.out.println("-".repeat(76));
        System.out.println("Total staff: " + staff.size());
    }

    private void printDoctors(List<DoctorResponseDTO> doctors) {
        System.out.printf("%-6s %-22s %-20s %-10s %-12s %-8s%n",
                "Doc ID", "Name", "Specialization", "Fee (Rs)", "Phone", "Status");
        System.out.println("-".repeat(82));
        for (DoctorResponseDTO d : doctors) {
            System.out.printf("%-6d %-22s %-20s %-10.2f %-12s %-8s%n",
                    d.getDoctorId(), d.getFullName(), d.getSpecialization(), d.getConsultationFee(),
                    d.getPhone() == null ? "-" : d.getPhone(),
                    d.isActive() ? "Active" : "Inactive");
        }
        System.out.println("-".repeat(82));
        System.out.println("Total doctors: " + doctors.size());
    }

    private void printSummary(HospitalSummaryResponseDTO s) {
        System.out.println("Total patients            : " + s.getTotalPatients());
        System.out.println("Active doctors            : " + s.getActiveDoctors());
        System.out.println("Active nurses              : " + s.getActiveNurses());
        System.out.println("Total active staff        : " + s.getTotalActiveStaff());
        System.out.println("Today's appointments      : " + s.getTodaysAppointments());
        System.out.println("Beds occupied             : " + s.getOccupiedBeds() + " / " + s.getTotalBeds());
        System.out.println("Pending prescriptions     : " + s.getPendingPrescriptions());
        System.out.println("Medicines low in stock    : " + s.getLowStockMedicines());
        System.out.println("Unpaid bills              : " + s.getUnpaidBills());
    }
}
