package com.hospital.nurse.dto;

/** Result of discharging a patient: how much the room charge comes to. */
public class DischargeResponseDTO {

    private final String patientName;
    private final int days;
    private final double chargePerDay;

    private DischargeResponseDTO(Builder b) {
        this.patientName = b.patientName;
        this.days = b.days;
        this.chargePerDay = b.chargePerDay;
    }

    public String getPatientName()  { return patientName; }
    public int getDays()            { return days; }
    public double getChargePerDay() { return chargePerDay; }
    public double getTotalCharge()  { return days * chargePerDay; }

    public static class Builder {
        private String patientName;
        private int days;
        private double chargePerDay;

        public Builder patientName(String v)  { this.patientName = v; return this; }
        public Builder days(int v)            { this.days = v; return this; }
        public Builder chargePerDay(double v) { this.chargePerDay = v; return this; }

        public DischargeResponseDTO build() {
            return new DischargeResponseDTO(this);
        }
    }
}
