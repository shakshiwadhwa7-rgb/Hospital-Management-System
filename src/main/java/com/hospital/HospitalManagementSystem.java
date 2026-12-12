package com.hospital;

import com.hospital.admin.controller.AdminController;
import com.hospital.doctor.controller.DoctorController;
import com.hospital.login.LoginService;
import com.hospital.model.User;
import com.hospital.nurse.controller.NurseController;
import com.hospital.pharmacist.controller.PharmacistController;
import com.hospital.receptionist.controller.ReceptionistController;
import com.hospital.util.DBConnection;
import com.hospital.util.InputHelper;

/**
 * Starting point of the program.
 * Shows the login screen, then opens the menu for the user's role.
 */
public class HospitalManagementSystem {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("      HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("==========================================");

        if (!DBConnection.getInstance().testConnection()) {
            System.out.println("Could not connect to MySQL.");
            System.out.println("Check that MySQL is running and database/schema.sql has been run.");
            return;
        }

        while (true) {
            InputHelper.printHeader("MAIN MENU");
            System.out.println("1. Login");
            System.out.println("2. Exit");
            int choice = InputHelper.readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    loginAndOpenMenu();
                    break;
                case 2:
                    System.out.println("Thank you for using Hospital Management System!");
                    return;
                default:
                    System.out.println("Invalid choice! Enter 1 or 2.");
            }
        }
    }

    private static void loginAndOpenMenu() {
        InputHelper.printHeader("LOGIN");
        String username = InputHelper.readString("Username: ");
        String password = InputHelper.readString("Password: ");

        User user = LoginService.login(username, password);
        if (user == null) {
            System.out.println("Wrong username or password!");
            return;
        }

        System.out.println("Welcome, " + user.getFullName() + "!");

        // Open the Controller for this role. Each teammate owns one module's
        // controller/service/dao/dto package set.
        switch (user.getRole()) {
            case "ADMIN":        new AdminController().show(user);        break;
            case "DOCTOR":       new DoctorController().show(user);       break;
            case "NURSE":        new NurseController().show(user);        break;
            case "RECEPTIONIST": new ReceptionistController().show(user); break;
            case "PHARMACIST":   new PharmacistController().show(user);   break;
            default: System.out.println("Unknown role: " + user.getRole());
        }

        System.out.println("Logged out successfully.");
    }
}
