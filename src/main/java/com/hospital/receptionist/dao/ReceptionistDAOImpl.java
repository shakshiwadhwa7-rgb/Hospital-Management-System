package com.hospital.receptionist.dao;

import com.hospital.receptionist.dto.ActiveDoctorResponseDTO;
import com.hospital.receptionist.dto.BillResponseDTO;
import com.hospital.receptionist.dto.PatientResponseDTO;
import com.hospital.receptionist.dto.ScheduledAppointmentResponseDTO;
import com.hospital.util.DBConnection;
import com.hospital.util.ReceptionistQueries;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of ReceptionistDAO. All Connections come from the Singleton DBConnection. */
public class ReceptionistDAOImpl implements ReceptionistDAO {

    @Override
    public int registerPatient(String name, int age, String gender, String phone,
                                String address, String bloodGroup) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(
                     ReceptionistQueries.REGISTER_PATIENT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setString(6, bloodGroup);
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
    public List<PatientResponseDTO> viewPatients(String keyword) {
        String sql = keyword == null
                ? ReceptionistQueries.VIEW_PATIENTS_ALL
                : ReceptionistQueries.VIEW_PATIENTS_SEARCH;
        List<PatientResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (keyword != null) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PatientResponseDTO.Builder()
                            .patientId(rs.getInt("patient_id"))
                            .name(rs.getString("name"))
                            .age(rs.getInt("age"))
                            .gender(rs.getString("gender"))
                            .phone(rs.getString("phone"))
                            .bloodGroup(rs.getString("blood_group"))
                            .address(rs.getString("address"))
                            .registeredOn(rs.getDate("registered_on"))
                            .build());
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public String getPatientName(int patientId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.GET_PATIENT_NAME)) {

            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<ActiveDoctorResponseDTO> viewActiveDoctors() {
        List<ActiveDoctorResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.VIEW_ACTIVE_DOCTORS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new ActiveDoctorResponseDTO.Builder()
                        .doctorId(rs.getInt("doctor_id"))
                        .fullName(rs.getString("full_name"))
                        .specialization(rs.getString("specialization"))
                        .consultationFee(rs.getDouble("consultation_fee"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean isActiveDoctor(int doctorId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.IS_ACTIVE_DOCTOR)) {

            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean isSlotTaken(int doctorId, LocalDate date, LocalTime time) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.IS_SLOT_TAKEN)) {

            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(time));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return true;   // on error, treat as taken (safe side)
    }

    @Override
    public int bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time, String reason) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(
                     ReceptionistQueries.BOOK_APPOINTMENT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, Date.valueOf(date));
            ps.setTime(4, Time.valueOf(time));
            ps.setString(5, reason);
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
    public List<ScheduledAppointmentResponseDTO> viewScheduledAppointments() {
        List<ScheduledAppointmentResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.VIEW_SCHEDULED_APPOINTMENTS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new ScheduledAppointmentResponseDTO.Builder()
                        .appointmentId(rs.getInt("appointment_id"))
                        .appointmentDate(rs.getDate("appointment_date"))
                        .appointmentTime(rs.getString("appointment_time").substring(0, 5))
                        .patientName(rs.getString("patient"))
                        .doctorName(rs.getString("doctor"))
                        .reason(rs.getString("reason"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean cancelAppointment(int appointmentId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.CANCEL_APPOINTMENT)) {

            ps.setInt(1, appointmentId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public double getUnbilledConsultation(int patientId) {
        return sumQuery(ReceptionistQueries.UNBILLED_CONSULTATION, patientId);
    }

    @Override
    public double getUnbilledMedicines(int patientId) {
        return sumQuery(ReceptionistQueries.UNBILLED_MEDICINES, patientId);
    }

    // Runs a SUM query that needs the patient_id twice
    private double sumQuery(String sql, int patientId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setInt(2, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public int saveBill(int patientId, double consultation, double medicine, double room, boolean paid) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(
                     ReceptionistQueries.SAVE_BILL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, patientId);
            ps.setDouble(2, consultation);
            ps.setDouble(3, medicine);
            ps.setDouble(4, room);
            ps.setDouble(5, consultation + medicine + room);
            ps.setString(6, paid ? "PAID" : "UNPAID");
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
    public List<BillResponseDTO> viewBills() {
        List<BillResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.VIEW_BILLS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new BillResponseDTO.Builder()
                        .billId(rs.getInt("bill_id"))
                        .billDate(rs.getDate("bill_date"))
                        .patientName(rs.getString("name"))
                        .consultationCharge(rs.getDouble("consultation_charge"))
                        .medicineCharge(rs.getDouble("medicine_charge"))
                        .roomCharge(rs.getDouble("room_charge"))
                        .totalAmount(rs.getDouble("total_amount"))
                        .paymentStatus(rs.getString("payment_status"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean markBillPaid(int billId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(ReceptionistQueries.MARK_BILL_PAID)) {

            ps.setInt(1, billId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }
}
