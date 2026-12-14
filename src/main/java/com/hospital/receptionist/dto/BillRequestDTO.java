package com.hospital.receptionist.dto;

/** Carries the data entered to generate a bill. */
public class BillRequestDTO {

    private final int patientId;
    private final double consultation;
    private final double medicine;
    private final double room;
    private final boolean paid;

    private BillRequestDTO(Builder b) {
        this.patientId = b.patientId;
        this.consultation = b.consultation;
        this.medicine = b.medicine;
        this.room = b.room;
        this.paid = b.paid;
    }

    public int getPatientId()      { return patientId; }
    public double getConsultation() { return consultation; }
    public double getMedicine()    { return medicine; }
    public double getRoom()        { return room; }
    public boolean isPaid()        { return paid; }
    public double getTotal()       { return consultation + medicine + room; }

    public static class Builder {
        private int patientId;
        private double consultation;
        private double medicine;
        private double room;
        private boolean paid;

        public Builder patientId(int v)      { this.patientId = v; return this; }
        public Builder consultation(double v) { this.consultation = v; return this; }
        public Builder medicine(double v)    { this.medicine = v; return this; }
        public Builder room(double v)        { this.room = v; return this; }
        public Builder paid(boolean v)       { this.paid = v; return this; }

        public BillRequestDTO build() {
            if (room < 0) {
                throw new IllegalStateException("room charge cannot be negative");
            }
            return new BillRequestDTO(this);
        }
    }
}
