package com.hospital.doctor.dao;

import com.hospital.doctor.dto.AppointmentResponseDTO;
import com.hospital.doctor.dto.MedicineStockResponseDTO;
import com.hospital.doctor.dto.PatientDetailsResponseDTO;
import com.hospital.doctor.dto.PrescriptionHistoryResponseDTO;
import com.hospital.doctor.dto.PrescriptionItemDTO;
import com.hospital.doctor.dto.PrescriptionRequestDTO;
import com.hospital.doctor.dto.VisitResponseDTO;
import com.hospital.util.DBConnection;
import com.hospital.util.DoctorQueries;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of DoctorDAO. All Connections come from the Singleton DBConnection. */
public class DoctorDAOImpl implements DoctorDAO {

    @Override
    public int getDoctorId(int userId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.GET_DOCTOR_ID)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("doctor_id");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public List<AppointmentResponseDTO> viewAppointments(int doctorId, boolean todayOnly) {
        String sql = todayOnly ? DoctorQueries.VIEW_APPOINTMENTS_TODAY : DoctorQueries.VIEW_APPOINTMENTS_ALL;
        List<AppointmentResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AppointmentResponseDTO.Builder()
                            .appointmentId(rs.getInt("appointment_id"))
                            .appointmentDate(rs.getDate("appointment_date"))
                            .appointmentTime(rs.getString("appointment_time").substring(0, 5))
                            .patientId(rs.getInt("patient_id"))
                            .patientName(rs.getString("name"))
                            .age(rs.getInt("age"))
                            .gender(rs.getString("gender"))
                            .reason(rs.getString("reason"))
                            .status(rs.getString("status"))
                            .build());
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public PatientDetailsResponseDTO getPatientDetails(int patientId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.GET_PATIENT_DETAILS)) {

            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new PatientDetailsResponseDTO.Builder()
                        .name(rs.getString("name"))
                        .age(rs.getInt("age"))
                        .gender(rs.getString("gender"))
                        .bloodGroup(rs.getString("blood_group"))
                        .phone(rs.getString("phone"))
                        .build();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<VisitResponseDTO> getPatientVisits(int patientId) {
        List<VisitResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.GET_PATIENT_VISITS)) {

            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new VisitResponseDTO.Builder()
                            .appointmentDate(rs.getDate("appointment_date"))
                            .doctorName(rs.getString("doctor"))
                            .reason(rs.getString("reason"))
                            .status(rs.getString("status"))
                            .build());
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<PrescriptionHistoryResponseDTO> getPatientPrescriptions(int patientId) {
        List<PrescriptionHistoryResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.GET_PATIENT_PRESCRIPTIONS)) {

            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PrescriptionHistoryResponseDTO.Builder()
                            .prescriptionId(rs.getInt("prescription_id"))
                            .createdOn(rs.getDate("created_on"))
                            .diagnosis(rs.getString("diagnosis"))
                            .notes(rs.getString("notes"))
                            .status(rs.getString("status"))
                            .medicines(rs.getString("medicines"))
                            .build());
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public int getScheduledAppointmentPatient(int appointmentId, int doctorId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.GET_SCHEDULED_APPOINTMENT_PATIENT)) {

            ps.setInt(1, appointmentId);
            ps.setInt(2, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("patient_id");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public List<MedicineStockResponseDTO> viewMedicines() {
        List<MedicineStockResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.VIEW_MEDICINES);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new MedicineStockResponseDTO.Builder()
                        .medicineId(rs.getInt("medicine_id"))
                        .name(rs.getString("name"))
                        .stockQty(rs.getInt("stock_qty"))
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean medicineExists(int medicineId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.MEDICINE_EXISTS)) {

            ps.setInt(1, medicineId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Saves a prescription inside ONE JDBC TRANSACTION:
     *   a) insert into prescriptions, reading back the new auto-increment ID
     *   b) insert every medicine line into prescription_items
     *   c) mark the appointment COMPLETED
     * If anything fails, the whole transaction is rolled back so the
     * database never ends up with a half-saved prescription.
     *
     * Note: a transaction needs ONE Connection shared across several
     * statements, so it cannot be opened with try-with-resources the same
     * way a single query can - it is closed manually in `finally`.
     */
    @Override
    public boolean savePrescription(PrescriptionRequestDTO request) {
        Connection con = null;
        try {
            con = DBConnection.getInstance().getConnection();
            con.setAutoCommit(false);   // start transaction

            int prescriptionId;
            try (PreparedStatement ps = con.prepareStatement(
                    DoctorQueries.INSERT_PRESCRIPTION, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, request.getAppointmentId());
                ps.setInt(2, request.getPatientId());
                ps.setInt(3, request.getDoctorId());
                ps.setString(4, request.getDiagnosis());
                ps.setString(5, request.getNotes());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    prescriptionId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(DoctorQueries.INSERT_PRESCRIPTION_ITEM)) {
                for (PrescriptionItemDTO item : request.getItems()) {
                    ps.setInt(1, prescriptionId);
                    ps.setInt(2, item.getMedicineId());
                    ps.setInt(3, item.getQuantity());
                    ps.setString(4, item.getDosage());
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    DoctorQueries.MARK_APPOINTMENT_COMPLETED_BY_PRESCRIPTION)) {
                ps.setInt(1, request.getAppointmentId());
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Prescription #" + prescriptionId + " saved.");
            return true;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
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
    public boolean markCompleted(int appointmentId, int doctorId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(DoctorQueries.MARK_COMPLETED)) {

            ps.setInt(1, appointmentId);
            ps.setInt(2, doctorId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }
}
