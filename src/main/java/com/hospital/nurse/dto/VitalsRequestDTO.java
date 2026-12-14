package com.hospital.nurse.dto;

/** Carries the vitals a nurse types in for a patient. */
public class VitalsRequestDTO {

    private final int patientId;
    private final int nurseUserId;
    private final String bp;
    private final double temperature;
    private final int pulse;

    private VitalsRequestDTO(Builder b) {
        this.patientId = b.patientId;
        this.nurseUserId = b.nurseUserId;
        this.bp = b.bp;
        this.temperature = b.temperature;
        this.pulse = b.pulse;
    }

    public int getPatientId()      { return patientId; }
    public int getNurseUserId()    { return nurseUserId; }
    public String getBp()          { return bp; }
    public double getTemperature() { return temperature; }
    public int getPulse()          { return pulse; }

    public static class Builder {
        private int patientId;
        private int nurseUserId;
        private String bp;
        private double temperature;
        private int pulse;

        public Builder patientId(int v)      { this.patientId = v; return this; }
        public Builder nurseUserId(int v)    { this.nurseUserId = v; return this; }
        public Builder bp(String v)          { this.bp = v; return this; }
        public Builder temperature(double v) { this.temperature = v; return this; }
        public Builder pulse(int v)          { this.pulse = v; return this; }

        public VitalsRequestDTO build() {
            if (bp == null || bp.isBlank()) {
                throw new IllegalStateException("bp is required");
            }
            return new VitalsRequestDTO(this);
        }
    }
}
