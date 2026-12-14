package com.hospital.pharmacist.dto;

import java.sql.Date;

/** One row of the "View Pending Prescriptions" screen. */
public class PendingPrescriptionResponseDTO {

    private final int prescriptionId;
    private final Date createdOn;
    private final String patientName;
    private final String doctorName;
    private final String diagnosis;
    private final String medicines;

    private PendingPrescriptionResponseDTO(Builder b) {
        this.prescriptionId = b.prescriptionId;
        this.createdOn = b.createdOn;
        this.patientName = b.patientName;
        this.doctorName = b.doctorName;
        this.diagnosis = b.diagnosis;
        this.medicines = b.medicines;
    }

    public int getPrescriptionId() { return prescriptionId; }
    public Date getCreatedOn()     { return createdOn; }
    public String getPatientName() { return patientName; }
    public String getDoctorName()  { return doctorName; }
    public String getDiagnosis()   { return diagnosis; }
    public String getMedicines()   { return medicines; }

    public static class Builder {
        private int prescriptionId;
        private Date createdOn;
        private String patientName;
        private String doctorName;
        private String diagnosis;
        private String medicines;

        public Builder prescriptionId(int v) { this.prescriptionId = v; return this; }
        public Builder createdOn(Date v)     { this.createdOn = v; return this; }
        public Builder patientName(String v) { this.patientName = v; return this; }
        public Builder doctorName(String v)  { this.doctorName = v; return this; }
        public Builder diagnosis(String v)   { this.diagnosis = v; return this; }
        public Builder medicines(String v)   { this.medicines = v; return this; }

        public PendingPrescriptionResponseDTO build() {
            return new PendingPrescriptionResponseDTO(this);
        }
    }
}
