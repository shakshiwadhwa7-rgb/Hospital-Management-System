package com.hospital.doctor.dto;

import java.sql.Date;

/** One row of a patient's visit history. */
public class VisitResponseDTO {

    private final Date appointmentDate;
    private final String doctorName;
    private final String reason;
    private final String status;

    private VisitResponseDTO(Builder b) {
        this.appointmentDate = b.appointmentDate;
        this.doctorName = b.doctorName;
        this.reason = b.reason;
        this.status = b.status;
    }

    public Date getAppointmentDate() { return appointmentDate; }
    public String getDoctorName()    { return doctorName; }
    public String getReason()        { return reason; }
    public String getStatus()        { return status; }

    public static class Builder {
        private Date appointmentDate;
        private String doctorName;
        private String reason;
        private String status;

        public Builder appointmentDate(Date v) { this.appointmentDate = v; return this; }
        public Builder doctorName(String v)    { this.doctorName = v; return this; }
        public Builder reason(String v)        { this.reason = v; return this; }
        public Builder status(String v)        { this.status = v; return this; }

        public VisitResponseDTO build() {
            return new VisitResponseDTO(this);
        }
    }
}
