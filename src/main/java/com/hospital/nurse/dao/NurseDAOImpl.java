package com.hospital.nurse.dao;

import com.hospital.nurse.dto.BedResponseDTO;
import com.hospital.nurse.dto.DischargeResponseDTO;
import com.hospital.nurse.dto.VitalsResponseDTO;
import com.hospital.util.DBConnection;
import com.hospital.util.NurseQueries;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of NurseDAO. All Connections come from the Singleton DBConnection. */
public class NurseDAOImpl implements NurseDAO {

    @Override
    public List<BedResponseDTO> viewBeds(boolean onlyFree) {
        String sql = onlyFree ? NurseQueries.VIEW_BEDS_FREE : NurseQueries.VIEW_BEDS_ALL;
        List<BedResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                boolean occupied = rs.getBoolean("is_occupied");
                list.add(new BedResponseDTO.Builder()
                        .bedId(rs.getInt("bed_id"))
                        .wardName(rs.getString("ward_name"))
                        .bedNumber(rs.getString("bed_number"))
                        .chargePerDay(rs.getDouble("charge_per_day"))
                        .occupied(occupied)
                        .patientName(occupied ? rs.getString("name") : null)
                        .admittedOn(occupied ? rs.getDate("admitted_on") : null)
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<BedResponseDTO> viewOccupiedBeds() {
        List<BedResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(NurseQueries.VIEW_OCCUPIED_BEDS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new BedResponseDTO.Builder()
                        .bedId(rs.getInt("bed_id"))
                        .wardName(rs.getString("ward_name"))
                        .bedNumber(rs.getString("bed_number"))
                        .patientId(rs.getInt("patient_id"))
                        .patientName(rs.getString("name"))
                        .admittedOn(rs.getDate("admitted_on"))
                        .occupied(true)
                        .build());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public String getPatientName(int patientId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(NurseQueries.GET_PATIENT_NAME)) {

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
    public boolean patientHasBed(int patientId) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(NurseQueries.PATIENT_HAS_BED)) {

            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean allotBed(int bedId, int patientId) {
        // "AND is_occupied = FALSE" in the SQL makes sure we never give away an occupied bed
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(NurseQueries.ALLOT_BED)) {

            ps.setInt(1, patientId);
            ps.setInt(2, bedId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public DischargeResponseDTO dischargePatient(int bedId) {
        try (Connection con = DBConnection.getInstance().getConnection()) {

            String name;
            int days;
            double perDay;

            try (PreparedStatement ps = con.prepareStatement(NurseQueries.DISCHARGE_SELECT)) {
                ps.setInt(1, bedId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;    // bed not occupied / wrong ID
                    }
                    name = rs.getString("name");
                    days = rs.getInt("days");
                    perDay = rs.getDouble("charge_per_day");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(NurseQueries.DISCHARGE_UPDATE)) {
                ps.setInt(1, bedId);
                ps.executeUpdate();
            }

            return new DischargeResponseDTO.Builder()
                    .patientName(name)
                    .days(days)
                    .chargePerDay(perDay)
                    .build();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean recordVitals(int patientId, int nurseUserId, String bp, double temperature, int pulse) {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(NurseQueries.RECORD_VITALS)) {

            ps.setInt(1, patientId);
            ps.setInt(2, nurseUserId);
            ps.setString(3, bp);
            ps.setDouble(4, temperature);
            ps.setInt(5, pulse);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<VitalsResponseDTO> viewVitals(int patientId) {
        List<VitalsResponseDTO> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(NurseQueries.VIEW_VITALS)) {

            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new VitalsResponseDTO.Builder()
                            .recordedAt(rs.getTimestamp("recorded_at").toString().substring(0, 16))
                            .bp(rs.getString("bp"))
                            .temperature(rs.getDouble("temperature"))
                            .pulse(rs.getInt("pulse"))
                            .nurseName(rs.getString("nurse"))
                            .build());
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }
}
