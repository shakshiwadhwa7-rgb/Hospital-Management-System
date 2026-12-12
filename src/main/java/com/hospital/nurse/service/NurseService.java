package com.hospital.nurse.service;

import com.hospital.nurse.dto.BedResponseDTO;
import com.hospital.nurse.dto.DischargeResponseDTO;
import com.hospital.nurse.dto.VitalsRequestDTO;
import com.hospital.nurse.dto.VitalsResponseDTO;

import java.util.List;

/** Declares the Nurse business operations. */
public interface NurseService {

    List<BedResponseDTO> viewBeds(boolean onlyFree);

    List<BedResponseDTO> viewOccupiedBeds();

    String getPatientName(int patientId);

    boolean patientHasBed(int patientId);

    boolean allotBed(int bedId, int patientId);

    DischargeResponseDTO dischargePatient(int bedId);

    boolean recordVitals(VitalsRequestDTO request);

    List<VitalsResponseDTO> viewVitals(int patientId);
}
