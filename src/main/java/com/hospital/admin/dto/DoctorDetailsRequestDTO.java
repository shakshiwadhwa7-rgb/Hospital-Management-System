package com.hospital.admin.dto;

/**
 * Carries specialization + consultation fee entered by the Admin for an
 * existing doctor's user account (Admin option 4).
 */
public class DoctorDetailsRequestDTO {

    private final int userId;
    private final String specialization;
    private final double consultationFee;

    private DoctorDetailsRequestDTO(Builder b) {
        this.userId = b.userId;
        this.specialization = b.specialization;
        this.consultationFee = b.consultationFee;
    }

    public int getUserId()               { return userId; }
    public String getSpecialization()    { return specialization; }
    public double getConsultationFee()   { return consultationFee; }

    public static class Builder {
        private int userId;
        private String specialization;
        private double consultationFee;

        public Builder userId(int userId) { this.userId = userId; return this; }
        public Builder specialization(String specialization) { this.specialization = specialization; return this; }
        public Builder consultationFee(double fee) { this.consultationFee = fee; return this; }

        public DoctorDetailsRequestDTO build() {
            if (specialization == null || specialization.isBlank()) {
                throw new IllegalStateException("specialization is required");
            }
            return new DoctorDetailsRequestDTO(this);
        }
    }
}
