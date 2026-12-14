package com.hospital.nurse.service;

import com.hospital.nurse.dao.NurseDAO;
import com.hospital.nurse.dao.NurseDAOImpl;
import com.hospital.nurse.dto.BedResponseDTO;
import com.hospital.nurse.dto.DischargeResponseDTO;
import com.hospital.nurse.dto.VitalsRequestDTO;
import com.hospital.nurse.dto.VitalsResponseDTO;

import java.util.List;

/** Business rules for the Nurse module. No SQL/JDBC here. */
public class NurseServiceImpl implements NurseService {

    private final NurseDAO nurseDAO = new NurseDAOImpl();

    @Override
    public List<BedResponseDTO> viewBeds(boolean onlyFree) {
        return nurseDAO.viewBeds(onlyFree);
    }

    @Override
    public List<BedResponseDTO> viewOccupiedBeds() {
        return nurseDAO.viewOccupiedBeds();
    }

    @Override
    public String getPatientName(int patientId) {
        return nurseDAO.getPatientName(patientId);
    }

    @Override
    public boolean patientHasBed(int patientId) {
        return nurseDAO.patientHasBed(patientId);
    }

    @Override
    public boolean allotBed(int bedId, int patientId) {
        return nurseDAO.allotBed(bedId, patientId);
    }

    @Override
    public DischargeResponseDTO dischargePatient(int bedId) {
        return nurseDAO.dischargePatient(bedId);
    }

    @Override
    public boolean recordVitals(VitalsRequestDTO request) {
        // Business validation: BP format, and safe human ranges for
        // temperature/pulse, so an obviously wrong reading never reaches the DB.
        if (!request.getBp().matches("\\d{2,3}/\\d{2,3}")) {
            System.out.println("BP must look like 120/80.");
            return false;
        }
        if (request.getTemperature() < 90 || request.getTemperature() > 110) {
            System.out.println("Temperature should be between 90 and 110 F.");
            return false;
        }
        if (request.getPulse() < 30 || request.getPulse() > 220) {
            System.out.println("Pulse should be between 30 and 220.");
            return false;
        }
        return nurseDAO.recordVitals(request.getPatientId(), request.getNurseUserId(),
                request.getBp(), request.getTemperature(), request.getPulse());
    }

    @Override
    public List<VitalsResponseDTO> viewVitals(int patientId) {
        return nurseDAO.viewVitals(patientId);
    }
}
