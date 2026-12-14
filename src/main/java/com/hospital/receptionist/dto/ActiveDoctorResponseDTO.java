package com.hospital.receptionist.dto;

/** One row of the "available doctors" list shown while booking. */
public class ActiveDoctorResponseDTO {

    private final int doctorId;
    private final String fullName;
    private final String specialization;
    private final double consultationFee;

    private ActiveDoctorResponseDTO(Builder b) {
        this.doctorId = b.doctorId;
        this.fullName = b.fullName;
        this.specialization = b.specialization;
        this.consultationFee = b.consultationFee;
    }

    public int getDoctorId()           { return doctorId; }
    public String getFullName()        { return fullName; }
    public String getSpecialization()  { return specialization; }
    public double getConsultationFee() { return consultationFee; }

    public static class Builder {
        private int doctorId;
        private String fullName;
        private String specialization;
        private double consultationFee;

        public Builder doctorId(int v)           { this.doctorId = v; return this; }
        public Builder fullName(String v)        { this.fullName = v; return this; }
        public Builder specialization(String v)  { this.specialization = v; return this; }
        public Builder consultationFee(double v) { this.consultationFee = v; return this; }

        public ActiveDoctorResponseDTO build() {
            return new ActiveDoctorResponseDTO(this);
        }
    }
}
