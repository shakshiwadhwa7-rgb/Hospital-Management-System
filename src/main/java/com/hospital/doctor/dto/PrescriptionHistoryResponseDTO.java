package com.hospital.doctor.dto;

import java.sql.Date;

/** One past prescription, shown inside a patient's history. */
public class PrescriptionHistoryResponseDTO {

    private final int prescriptionId;
    private final Date createdOn;
    private final String diagnosis;
    private final String notes;
    private final String status;
    private final String medicines;

    private PrescriptionHistoryResponseDTO(Builder b) {
        this.prescriptionId = b.prescriptionId;
        this.createdOn = b.createdOn;
        this.diagnosis = b.diagnosis;
        this.notes = b.notes;
        this.status = b.status;
        this.medicines = b.medicines;
    }

    public int getPrescriptionId() { return prescriptionId; }
    public Date getCreatedOn()     { return createdOn; }
    public String getDiagnosis()   { return diagnosis; }
    public String getNotes()       { return notes; }
    public String getStatus()      { return status; }
    public String getMedicines()   { return medicines; }

    public static class Builder {
        private int prescriptionId;
        private Date createdOn;
        private String diagnosis;
        private String notes;
        private String status;
        private String medicines;

        public Builder prescriptionId(int v) { this.prescriptionId = v; return this; }
        public Builder createdOn(Date v)     { this.createdOn = v; return this; }
        public Builder diagnosis(String v)   { this.diagnosis = v; return this; }
        public Builder notes(String v)       { this.notes = v; return this; }
        public Builder status(String v)      { this.status = v; return this; }
        public Builder medicines(String v)   { this.medicines = v; return this; }

        public PrescriptionHistoryResponseDTO build() {
            return new PrescriptionHistoryResponseDTO(this);
        }
    }
}
