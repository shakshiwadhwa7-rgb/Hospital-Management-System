package com.hospital.doctor.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Carries everything needed to save a new prescription. */
public class PrescriptionRequestDTO {

    private final int appointmentId;
    private final int patientId;
    private final int doctorId;
    private final String diagnosis;
    private final String notes;
    private final List<PrescriptionItemDTO> items;

    private PrescriptionRequestDTO(Builder b) {
        this.appointmentId = b.appointmentId;
        this.patientId = b.patientId;
        this.doctorId = b.doctorId;
        this.diagnosis = b.diagnosis;
        this.notes = b.notes;
        this.items = Collections.unmodifiableList(new ArrayList<>(b.items));
    }

    public int getAppointmentId()           { return appointmentId; }
    public int getPatientId()               { return patientId; }
    public int getDoctorId()                { return doctorId; }
    public String getDiagnosis()            { return diagnosis; }
    public String getNotes()                { return notes; }
    public List<PrescriptionItemDTO> getItems() { return items; }

    public static class Builder {
        private int appointmentId;
        private int patientId;
        private int doctorId;
        private String diagnosis;
        private String notes;
        private final List<PrescriptionItemDTO> items = new ArrayList<>();

        public Builder appointmentId(int v) { this.appointmentId = v; return this; }
        public Builder patientId(int v)     { this.patientId = v; return this; }
        public Builder doctorId(int v)      { this.doctorId = v; return this; }
        public Builder diagnosis(String v)  { this.diagnosis = v; return this; }
        public Builder notes(String v)      { this.notes = v; return this; }

        public Builder addItem(PrescriptionItemDTO item) {
            this.items.add(item);
            return this;
        }

        public PrescriptionRequestDTO build() {
            if (items.isEmpty()) {
                throw new IllegalStateException("at least one medicine is required");
            }
            return new PrescriptionRequestDTO(this);
        }
    }
}
