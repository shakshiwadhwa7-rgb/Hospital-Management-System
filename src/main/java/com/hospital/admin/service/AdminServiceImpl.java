package com.hospital.admin.service;

import com.hospital.admin.dao.AdminDAO;
import com.hospital.admin.dao.AdminDAOImpl;
import com.hospital.admin.dto.DoctorDetailsRequestDTO;
import com.hospital.admin.dto.DoctorResponseDTO;
import com.hospital.admin.dto.HospitalSummaryResponseDTO;
import com.hospital.admin.dto.StaffRequestDTO;
import com.hospital.admin.dto.StaffResponseDTO;

import java.util.List;
import java.util.Set;

/**
 * Business rules for the Admin module.
 * - Validates allowed roles and basic ranges (business validation).
 * - Coordinates calls to the DAO.
 * - Contains NO SQL and NO JDBC code - that lives only in AdminDAOImpl.
 */
public class AdminServiceImpl implements AdminService {

    private static final Set<String> ALLOWED_ROLES =
            Set.of("DOCTOR", "NURSE", "RECEPTIONIST", "PHARMACIST");

    private final AdminDAO adminDAO = new AdminDAOImpl();

    @Override
    public List<StaffResponseDTO> viewAllStaff() {
        return adminDAO.viewAllStaff();
    }

    @Override
    public int addStaff(StaffRequestDTO request) {
        if (!ALLOWED_ROLES.contains(request.getRole())) {
            System.out.println("Role must be one of " + ALLOWED_ROLES + ".");
            return -1;
        }
        return adminDAO.addStaff(
                request.getUsername(),
                request.getPassword(),
                request.getRole(),
                request.getFullName(),
                request.getPhone());
    }

    @Override
    public boolean deactivateStaff(int userId) {
        // ADMIN-role protection is already enforced inside the SQL
        // (role <> 'ADMIN'); the Service layer just forwards the request.
        return adminDAO.deactivateStaff(userId);
    }

    @Override
    public List<StaffResponseDTO> viewDoctorsWithoutDetails() {
        return adminDAO.viewDoctorsWithoutDetails();
    }

    @Override
    public boolean addDoctorDetails(DoctorDetailsRequestDTO request) {
        if (request.getConsultationFee() < 0) {
            System.out.println("Fee cannot be negative.");
            return false;
        }
        if (!adminDAO.isDoctorWithoutDetails(request.getUserId())) {
            System.out.println("This User ID is not a doctor awaiting details.");
            return false;
        }
        return adminDAO.addDoctorDetails(
                request.getUserId(), request.getSpecialization(), request.getConsultationFee());
    }

    @Override
    public List<DoctorResponseDTO> viewAllDoctors() {
        return adminDAO.viewAllDoctors();
    }

    @Override
    public HospitalSummaryResponseDTO viewHospitalSummary() {
        return adminDAO.viewHospitalSummary();
    }
}
