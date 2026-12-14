package com.hospital.nurse.dao;

import com.hospital.nurse.dto.BedResponseDTO;
import com.hospital.nurse.dto.DischargeResponseDTO;
import com.hospital.nurse.dto.VitalsResponseDTO;

import java.util.List;

/** Declares WHAT database operations the Nurse module supports. */
public interface NurseDAO {

    List<BedResponseDTO> viewBeds(boolean onlyFree);

    List<BedResponseDTO> viewOccupiedBeds();

    String getPatientName(int patientId);

    boolean patientHasBed(int patientId);

    boolean allotBed(int bedId, int patientId);

    DischargeResponseDTO dischargePatient(int bedId);

    boolean recordVitals(int patientId, int nurseUserId, String bp, double temperature, int pulse);

    List<VitalsResponseDTO> viewVitals(int patientId);
}
