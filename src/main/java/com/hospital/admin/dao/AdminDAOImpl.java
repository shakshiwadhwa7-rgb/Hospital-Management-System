package com.hospital.admin.dao;

import com.hospital.admin.dto.DoctorResponseDTO;
import com.hospital.admin.dto.HospitalSummaryResponseDTO;
import com.hospital.admin.dto.StaffResponseDTO;
import com.hospital.util.AdminQueries;
import com.hospital.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of AdminDAO.
 * - Gets every Connection from the Singleton: DBConnection.getInstance().getConnection()
 * - Uses PreparedStatement for every query (never Statement, so values are
 *   never concatenated into the SQL string - this blocks SQL injection)
 * - Uses try-with-resources so Connection / PreparedStatement / ResultSet
 *   are closed automatically the moment each block finishes, even if an
 *   exception is thrown
 * - Maps every ResultSet row into a Response DTO using that DTO's Builder,
 *   instead of printing tables itself (printing is the Controller's job)
 */
public class AdminDAOImpl implements AdminDAO {

    @Override
    public List<StaffResponseDTO> viewAllStaff() {
        List<StaffResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(AdminQueries.VIEW_ALL_STAFF);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new StaffResponseDTO.Builder()
                        .userId(rs.getInt("user_id"))
                        .username(rs.getString("username"))
                        .role(rs.getString("role"))
                        .fullName(rs.getString("full_name"))
                        .phone(rs.getString("phone"))
                        .active(rs.getBoolean("is_active"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public int addStaff(String username, String password, String role, String fullName, String phone) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(AdminQueries.ADD_STAFF,
                     PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.setString(4, fullName);
            ps.setString(5, phone);

            if (ps.executeUpdate() == 1) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);  // the new user_id
                    }
                }
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            // username column is UNIQUE, so the same username can't be used twice
            System.out.println("Username '" + username + "' already exists. Choose another.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return -1;  // failure
    }

    @Override
    public boolean deactivateStaff(int userId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(AdminQueries.DEACTIVATE_STAFF)) {

            ps.setInt(1, userId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<StaffResponseDTO> viewDoctorsWithoutDetails() {
        List<StaffResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(AdminQueries.VIEW_DOCTORS_WITHOUT_DETAILS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new StaffResponseDTO.Builder()
                        .userId(rs.getInt("user_id"))
                        .username(rs.getString("username"))
                        .fullName(rs.getString("full_name"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean isDoctorWithoutDetails(int userId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(AdminQueries.IS_DOCTOR_WITHOUT_DETAILS)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean addDoctorDetails(int userId, String specialization, double fee) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(AdminQueries.ADD_DOCTOR_DETAILS)) {

            ps.setInt(1, userId);
            ps.setString(2, specialization);
            ps.setDouble(3, fee);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<DoctorResponseDTO> viewAllDoctors() {
        List<DoctorResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(AdminQueries.VIEW_ALL_DOCTORS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new DoctorResponseDTO.Builder()
                        .doctorId(rs.getInt("doctor_id"))
                        .fullName(rs.getString("full_name"))
                        .specialization(rs.getString("specialization"))
                        .consultationFee(rs.getDouble("consultation_fee"))
                        .phone(rs.getString("phone"))
                        .active(rs.getBoolean("is_active"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public HospitalSummaryResponseDTO viewHospitalSummary() {
        try (Connection con = DBConnection.getInstance().getConnection()) {

            return new HospitalSummaryResponseDTO.Builder()
                    .totalPatients(count(con, AdminQueries.COUNT_PATIENTS))
                    .activeDoctors(count(con, AdminQueries.COUNT_ACTIVE_DOCTORS))
                    .activeNurses(count(con, AdminQueries.COUNT_ACTIVE_NURSES))
                    .totalActiveStaff(count(con, AdminQueries.COUNT_ACTIVE_STAFF))
                    .todaysAppointments(count(con, AdminQueries.COUNT_TODAYS_APPOINTMENTS))
                    .occupiedBeds(count(con, AdminQueries.COUNT_OCCUPIED_BEDS))
                    .totalBeds(count(con, AdminQueries.COUNT_ALL_BEDS))
                    .pendingPrescriptions(count(con, AdminQueries.COUNT_PENDING_PRESCRIPTIONS))
                    .lowStockMedicines(count(con, AdminQueries.COUNT_LOW_STOCK_MEDICINES))
                    .unpaidBills(count(con, AdminQueries.COUNT_UNPAID_BILLS))
                    .build();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return new HospitalSummaryResponseDTO.Builder().build();
    }

    // Runs a "SELECT COUNT(*) ..." query and returns the number
    private int count(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
