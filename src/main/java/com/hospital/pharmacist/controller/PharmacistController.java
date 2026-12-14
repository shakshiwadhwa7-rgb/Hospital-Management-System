package com.hospital.pharmacist.controller;

import com.hospital.pharmacist.dto.MedicineRequestDTO;
import com.hospital.pharmacist.dto.MedicineResponseDTO;
import com.hospital.pharmacist.dto.PendingPrescriptionResponseDTO;
import com.hospital.pharmacist.dto.PrescriptionCheckLineDTO;
import com.hospital.pharmacist.dto.PrescriptionCheckResponseDTO;
import com.hospital.pharmacist.service.PharmacistService;
import com.hospital.pharmacist.service.PharmacistServiceImpl;
import com.hospital.model.User;
import com.hospital.util.InputHelper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Pharmacist module: console menu + input. Only talks to PharmacistService. */
public class PharmacistController {

    private final PharmacistService pharmacistService = new PharmacistServiceImpl();

    public void show(User user) {
        while (true) {
            InputHelper.printHeader("PHARMACIST MENU");
            System.out.println("1. View Pending Prescriptions");
            System.out.println("2. Dispense Medicines");
            System.out.println("3. Add New Medicine");
            System.out.println("4. Update Medicine Stock");
            System.out.println("5. View All Medicines");
            System.out.println("6. View Low Stock / Expiring Medicines");
            System.out.println("7. Logout");
            int choice = InputHelper.readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    InputHelper.printHeader("PENDING PRESCRIPTIONS");
                    printPending(pharmacistService.viewPendingPrescriptions());
                    break;
                case 2: dispense(); break;
                case 3: addMedicine(); break;
                case 4: updateStock(); break;
                case 5:
                    InputHelper.printHeader("ALL MEDICINES");
                    printMedicines(pharmacistService.viewMedicines(false));
                    break;
                case 6:
                    InputHelper.printHeader("LOW STOCK / EXPIRING (stock < "
                            + pharmacistService.getLowStockLimit() + " or expiry within "
                            + pharmacistService.getExpiryAlertDays() + " days)");
                    List<MedicineResponseDTO> alerts = pharmacistService.viewMedicines(true);
                    printMedicines(alerts);
                    if (alerts.isEmpty()) {
                        System.out.println("All medicines are fine.");
                    }
                    break;
                case 7: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private void dispense() {
        InputHelper.printHeader("DISPENSE MEDICINES");

        List<PendingPrescriptionResponseDTO> pending = pharmacistService.viewPendingPrescriptions();
        printPending(pending);
        if (pending.isEmpty()) {
            return;
        }

        int prescriptionId = InputHelper.readInt("Enter Prescription ID to dispense (0 to go back): ");
        if (prescriptionId == 0) {
            return;
        }

        System.out.println();
        PrescriptionCheckResponseDTO check = pharmacistService.checkPrescription(prescriptionId);
        if (check.getStatus() == PrescriptionCheckResponseDTO.NOT_FOUND) {
            System.out.println("No PENDING prescription with ID " + prescriptionId);
            return;
        }
        printCheck(check);
        if (check.getStatus() == PrescriptionCheckResponseDTO.PROBLEM) {
            System.out.println("Cannot dispense: some medicine is EXPIRED or LOW in stock.");
            System.out.println("Update the stock first (option 4).");
            return;
        }

        int confirm = InputHelper.readInt("Give these medicines to the patient? 1. Yes  2. No : ");
        if (confirm != 1) {
            System.out.println("Cancelled.");
            return;
        }

        if (pharmacistService.dispense(prescriptionId)) {
            System.out.println("Medicines dispensed. Stock updated and prescription marked DISPENSED.");
            System.out.println("The Receptionist will now include these medicines in the bill.");
        }
    }

    private void addMedicine() {
        InputHelper.printHeader("ADD NEW MEDICINE");

        String name = InputHelper.readString("Medicine name (e.g. Ibuprofen 400mg): ");
        String manufacturer = InputHelper.readString("Manufacturer: ");
        double price = InputHelper.readDouble("Price per unit (Rs): ");
        int stock = InputHelper.readInt("Opening stock quantity: ");

        LocalDate expiry;
        try {
            expiry = LocalDate.parse(InputHelper.readString("Expiry date (YYYY-MM-DD): "));
        } catch (DateTimeParseException e) {
            System.out.println("Wrong date format. Use YYYY-MM-DD, e.g. 2028-03-31.");
            return;
        }

        MedicineRequestDTO request = new MedicineRequestDTO.Builder()
                .name(name)
                .manufacturer(manufacturer)
                .price(price)
                .stock(stock)
                .expiry(expiry)
                .build();

        int newId = pharmacistService.addMedicine(request);
        if (newId != -1) {
            System.out.println("Medicine added! Medicine ID: " + newId);
        } else {
            System.out.println("Medicine was NOT added.");
        }
    }

    private void updateStock() {
        InputHelper.printHeader("UPDATE MEDICINE STOCK");
        printMedicines(pharmacistService.viewMedicines(false));

        int medicineId = InputHelper.readInt("Enter Medicine ID (0 to go back): ");
        if (medicineId == 0) {
            return;
        }

        int qty = InputHelper.readInt("Quantity received (to add to stock): ");
        if (pharmacistService.addStock(medicineId, qty)) {
            System.out.println("Stock updated: +" + qty);
        } else {
            System.out.println("No medicine with ID " + medicineId);
        }
    }

    private void printPending(List<PendingPrescriptionResponseDTO> list) {
        for (PendingPrescriptionResponseDTO p : list) {
            System.out.println("Prescription #" + p.getPrescriptionId() + "   Date: " + p.getCreatedOn());
            System.out.println("   Patient   : " + p.getPatientName());
            System.out.println("   Doctor    : " + p.getDoctorName());
            System.out.println("   Diagnosis : " + p.getDiagnosis());
            System.out.println("   Medicines : " + (p.getMedicines() == null ? "-" : p.getMedicines()));
            System.out.println("-".repeat(60));
        }
        if (list.isEmpty()) {
            System.out.println("No pending prescriptions.");
        } else {
            System.out.println("Pending prescriptions: " + list.size());
        }
    }

    private void printCheck(PrescriptionCheckResponseDTO check) {
        System.out.printf("%-22s %-5s %-24s %-6s %-9s %-10s%n",
                "Medicine", "Qty", "Dosage", "Stock", "Amount", "Check");
        System.out.println("-".repeat(80));
        for (PrescriptionCheckLineDTO line : check.getLines()) {
            System.out.printf("%-22s %-5d %-24s %-6d %-9.2f %-10s%n",
                    line.getMedicineName(), line.getQuantity(), line.getDosage(),
                    line.getStockQty(), line.getAmount(), line.getCheck());
        }
        System.out.println("-".repeat(80));
        System.out.printf("Total medicine amount: Rs %.2f%n", check.getTotal());
    }

    private void printMedicines(List<MedicineResponseDTO> medicines) {
        System.out.printf("%-5s %-22s %-14s %-9s %-6s %-11s %-16s%n",
                "ID", "Medicine", "Manufacturer", "Price", "Stock", "Expiry", "Alert");
        System.out.println("-".repeat(88));
        for (MedicineResponseDTO m : medicines) {
            System.out.printf("%-5d %-22s %-14s %-9.2f %-6d %-11s %-16s%n",
                    m.getMedicineId(), m.getName(),
                    m.getManufacturer() == null ? "-" : m.getManufacturer(),
                    m.getPrice(), m.getStockQty(), m.getExpiryDate(), m.getAlert());
        }
        System.out.println("-".repeat(88));
        System.out.println("Medicines shown: " + medicines.size());
    }
}
