package com.hospital.pharmacist.dao;

import com.hospital.pharmacist.dto.MedicineResponseDTO;
import com.hospital.pharmacist.dto.PendingPrescriptionResponseDTO;
import com.hospital.pharmacist.dto.PrescriptionCheckLineDTO;
import com.hospital.pharmacist.dto.PrescriptionCheckResponseDTO;
import com.hospital.util.DBConnection;
import com.hospital.util.PharmacistQueries;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of PharmacistDAO. All Connections come from the Singleton DBConnection. */
public class PharmacistDAOImpl implements PharmacistDAO {

    public static final int LOW_STOCK_LIMIT = 50;
    public static final int EXPIRY_ALERT_DAYS = 90;

    @Override
    public List<PendingPrescriptionResponseDTO> viewPendingPrescriptions() {
        List<PendingPrescriptionResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(PharmacistQueries.VIEW_PENDING_PRESCRIPTIONS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new PendingPrescriptionResponseDTO.Builder()
                        .prescriptionId(rs.getInt("prescription_id"))
                        .createdOn(rs.getDate("created_on"))
                        .patientName(rs.getString("patient"))
                        .doctorName(rs.getString("doctor"))
                        .diagnosis(rs.getString("diagnosis"))
                        .medicines(rs.getString("medicines"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public PrescriptionCheckResponseDTO checkPrescription(int prescriptionId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(PharmacistQueries.CHECK_PRESCRIPTION)) {

            ps.setInt(1, prescriptionId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                boolean ok = true;
                double total = 0;
                PrescriptionCheckResponseDTO.Builder result = new PrescriptionCheckResponseDTO.Builder();

                while (rs.next()) {
                    found = true;
                    int qty = rs.getInt("quantity");
                    int stock = rs.getInt("stock_qty");
                    double amount = qty * rs.getDouble("price");
                    LocalDate expiry = rs.getDate("expiry_date").toLocalDate();

                    String check = "OK";
                    if (expiry.isBefore(LocalDate.now())) {
                        check = "EXPIRED";
                        ok = false;
                    } else if (stock < qty) {
                        check = "LOW STOCK";
                        ok = false;
                    }

                    result.addLine(new PrescriptionCheckLineDTO.Builder()
                            .medicineName(rs.getString("name"))
                            .quantity(qty)
                            .dosage(rs.getString("dosage"))
                            .stockQty(stock)
                            .amount(amount)
                            .check(check)
                            .build());
                    total += amount;
                }

                if (!found) {
                    return new PrescriptionCheckResponseDTO.Builder()
                            .status(PrescriptionCheckResponseDTO.NOT_FOUND).build();
                }
                return result.status(ok ? PrescriptionCheckResponseDTO.OK : PrescriptionCheckResponseDTO.PROBLEM)
                        .total(total)
                        .build();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return new PrescriptionCheckResponseDTO.Builder().status(PrescriptionCheckResponseDTO.NOT_FOUND).build();
    }

    /**
     * Dispenses a prescription in ONE TRANSACTION:
     *   a) reduce stock of every medicine in it
     *   b) mark the prescription DISPENSED
     * If any medicine does not have enough stock, everything is rolled back.
     * A transaction needs ONE shared Connection, so it is closed manually
     * in `finally` instead of try-with-resources.
     */
    @Override
    public boolean dispense(int prescriptionId) {
        Connection con = null;
        try {
            con = DBConnection.getInstance().getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement items = con.prepareStatement(PharmacistQueries.DISPENSE_GET_ITEMS);
                 PreparedStatement stock = con.prepareStatement(PharmacistQueries.DISPENSE_REDUCE_STOCK)) {

                items.setInt(1, prescriptionId);
                try (ResultSet rs = items.executeQuery()) {
                    while (rs.next()) {
                        int qty = rs.getInt("quantity");
                        stock.setInt(1, qty);
                        stock.setInt(2, rs.getInt("medicine_id"));
                        stock.setInt(3, qty);
                        if (stock.executeUpdate() != 1) {
                            throw new SQLException("Not enough stock for medicine ID " + rs.getInt("medicine_id"));
                        }
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(PharmacistQueries.DISPENSE_MARK_STATUS)) {
                ps.setInt(1, prescriptionId);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Prescription is not pending any more.");
                }
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Could not dispense: " + e.getMessage());
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException e) {
                // ignore
            }
        }
        return false;
    }

    @Override
    public int addMedicine(String name, String manufacturer, double price, int stock, LocalDate expiry) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(
                     PharmacistQueries.ADD_MEDICINE, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, manufacturer);
            ps.setDouble(3, price);
            ps.setInt(4, stock);
            ps.setDate(5, Date.valueOf(expiry));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public boolean addStock(int medicineId, int quantity) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(PharmacistQueries.ADD_STOCK)) {

            ps.setInt(1, quantity);
            ps.setInt(2, medicineId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<MedicineResponseDTO> viewMedicines(boolean onlyAlerts) {
        String sql = onlyAlerts ? PharmacistQueries.VIEW_MEDICINES_ALERTS : PharmacistQueries.VIEW_MEDICINES_ALL;
        List<MedicineResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (onlyAlerts) {
                ps.setInt(1, LOW_STOCK_LIMIT);
                ps.setInt(2, EXPIRY_ALERT_DAYS);
            }

            try (ResultSet rs = ps.executeQuery()) {
                LocalDate today = LocalDate.now();
                while (rs.next()) {
                    int stock = rs.getInt("stock_qty");
                    LocalDate expiry = rs.getDate("expiry_date").toLocalDate();

                    String alert = "-";
                    if (expiry.isBefore(today)) {
                        alert = "EXPIRED";
                    } else if (!expiry.isAfter(today.plusDays(EXPIRY_ALERT_DAYS))) {
                        alert = "EXPIRING SOON";
                    } else if (stock < LOW_STOCK_LIMIT) {
                        alert = "LOW STOCK";
                    }

                    list.add(new MedicineResponseDTO.Builder()
                            .medicineId(rs.getInt("medicine_id"))
                            .name(rs.getString("name"))
                            .manufacturer(rs.getString("manufacturer"))
                            .price(rs.getDouble("price"))
                            .stockQty(stock)
                            .expiryDate(rs.getDate("expiry_date"))
                            .alert(alert)
                            .build());
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }
}
