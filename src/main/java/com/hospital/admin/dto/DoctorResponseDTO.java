package com.hospital.admin.dto;

/** One row of the "View All Doctors" screen. */
public class DoctorResponseDTO {

    private final int doctorId;
    private final String fullName;
    private final String specialization;
    private final double consultationFee;
    private final String phone;
    private final boolean active;

    private DoctorResponseDTO(Builder b) {
        this.doctorId = b.doctorId;
        this.fullName = b.fullName;
        this.specialization = b.specialization;
        this.consultationFee = b.consultationFee;
        this.phone = b.phone;
        this.active = b.active;
    }

    public int getDoctorId()           { return doctorId; }
    public String getFullName()        { return fullName; }
    public String getSpecialization()  { return specialization; }
    public double getConsultationFee() { return consultationFee; }
    public String getPhone()           { return phone; }
    public boolean isActive()          { return active; }

    public static class Builder {
        private int doctorId;
        private String fullName;
        private String specialization;
        private double consultationFee;
        private String phone;
        private boolean active;

        public Builder doctorId(int doctorId) { this.doctorId = doctorId; return this; }
        public Builder fullName(String fullName) { this.fullName = fullName; return this; }
        public Builder specialization(String specialization) { this.specialization = specialization; return this; }
        public Builder consultationFee(double fee) { this.consultationFee = fee; return this; }
        public Builder phone(String phone) { this.phone = phone; return this; }
        public Builder active(boolean active) { this.active = active; return this; }

        public DoctorResponseDTO build() {
            return new DoctorResponseDTO(this);
        }
    }
}
