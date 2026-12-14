package com.hospital.nurse.dto;

import java.sql.Date;

/** One row of the bed list (free or occupied). */
public class BedResponseDTO {

    private final int bedId;
    private final String wardName;
    private final String bedNumber;
    private final double chargePerDay;
    private final boolean occupied;
    private final int patientId;
    private final String patientName;
    private final Date admittedOn;

    private BedResponseDTO(Builder b) {
        this.bedId = b.bedId;
        this.wardName = b.wardName;
        this.bedNumber = b.bedNumber;
        this.chargePerDay = b.chargePerDay;
        this.occupied = b.occupied;
        this.patientId = b.patientId;
        this.patientName = b.patientName;
        this.admittedOn = b.admittedOn;
    }

    public int getBedId()           { return bedId; }
    public String getWardName()     { return wardName; }
    public String getBedNumber()    { return bedNumber; }
    public double getChargePerDay() { return chargePerDay; }
    public boolean isOccupied()     { return occupied; }
    public int getPatientId()       { return patientId; }
    public String getPatientName()  { return patientName; }
    public Date getAdmittedOn()     { return admittedOn; }

    public static class Builder {
        private int bedId;
        private String wardName;
        private String bedNumber;
        private double chargePerDay;
        private boolean occupied;
        private int patientId;
        private String patientName;
        private Date admittedOn;

        public Builder bedId(int v)           { this.bedId = v; return this; }
        public Builder wardName(String v)     { this.wardName = v; return this; }
        public Builder bedNumber(String v)    { this.bedNumber = v; return this; }
        public Builder chargePerDay(double v) { this.chargePerDay = v; return this; }
        public Builder occupied(boolean v)    { this.occupied = v; return this; }
        public Builder patientId(int v)       { this.patientId = v; return this; }
        public Builder patientName(String v)  { this.patientName = v; return this; }
        public Builder admittedOn(Date v)     { this.admittedOn = v; return this; }

        public BedResponseDTO build() {
            return new BedResponseDTO(this);
        }
    }
}
