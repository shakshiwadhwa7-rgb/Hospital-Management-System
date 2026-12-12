package com.hospital.admin.service;

import com.hospital.admin.dto.DoctorResponseDTO;
import com.hospital.admin.dto.HospitalSummaryResponseDTO;
import com.hospital.admin.dto.StaffRequestDTO;
import com.hospital.admin.dto.StaffResponseDTO;
import com.hospital.admin.dto.DoctorDetailsRequestDTO;

import java.util.List;

/**
 * Declares the Admin business operations. The Controller only ever calls
 * methods on this interface - it never touches AdminDAO or SQL directly.
 */
public interface AdminService {

    List<StaffResponseDTO> viewAllStaff();

    /**
     * Creates a new staff account. Returns the generated user_id on
     * success, or -1 on failure.
     */
    int addStaff(StaffRequestDTO request);

    boolean deactivateStaff(int userId);

    List<StaffResponseDTO> viewDoctorsWithoutDetails();

    boolean addDoctorDetails(DoctorDetailsRequestDTO request);

    List<DoctorResponseDTO> viewAllDoctors();

    HospitalSummaryResponseDTO viewHospitalSummary();
}
