package com.hospital.admin.dao;

import com.hospital.admin.dto.DoctorResponseDTO;
import com.hospital.admin.dto.HospitalSummaryResponseDTO;
import com.hospital.admin.dto.StaffResponseDTO;

import java.util.List;

/**
 * Declares WHAT database operations the Admin module supports.
 * It says nothing about HOW they are done (no SQL here) - that is
 * AdminDAOImpl's job. The Service layer only ever talks to this interface,
 * never to AdminDAOImpl directly, so the JDBC implementation could be
 * swapped out later without touching the Service layer.
 */
public interface AdminDAO {

    List<StaffResponseDTO> viewAllStaff();

    /**
     * Inserts a new staff row into the users table.
     * Returns the auto-generated user_id on success, or -1 on failure.
     */
    int addStaff(String username, String password, String role, String fullName, String phone);

    boolean deactivateStaff(int userId);

    List<StaffResponseDTO> viewDoctorsWithoutDetails();

    boolean isDoctorWithoutDetails(int userId);

    boolean addDoctorDetails(int userId, String specialization, double fee);

    List<DoctorResponseDTO> viewAllDoctors();

    HospitalSummaryResponseDTO viewHospitalSummary();
}
