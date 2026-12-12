package com.hospital.receptionist.dto;

import java.sql.Date;

/** One row of the scheduled-appointments list, used before cancelling. */
public class ScheduledAppointmentResponseDTO {

    private final int appointmentId;
    private final Date appointmentDate;
    private final String appointmentTime;
    private final String patientName;
    private final String doctorName;
    private final String reason;

    private ScheduledAppointmentResponseDTO(Builder b) {
        this.appointmentId = b.appointmentId;
        this.appointmentDate = b.appointmentDate;
        this.appointmentTime = b.appointmentTime;
        this.patientName = b.patientName;
        this.doctorName = b.doctorName;
        this.reason = b.reason;
    }

    public int getAppointmentId()      { return appointmentId; }
    public Date getAppointmentDate()   { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public String getPatientName()     { return patientName; }
    public String getDoctorName()      { return doctorName; }
    public String getReason()          { return reason; }

    public static class Builder {
        private int appointmentId;
        private Date appointmentDate;
        private String appointmentTime;
        private String patientName;
        private String doctorName;
        private String reason;

        public Builder appointmentId(int v)      { this.appointmentId = v; return this; }
        public Builder appointmentDate(Date v)   { this.appointmentDate = v; return this; }
        public Builder appointmentTime(String v) { this.appointmentTime = v; return this; }
        public Builder patientName(String v)     { this.patientName = v; return this; }
        public Builder doctorName(String v)      { this.doctorName = v; return this; }
        public Builder reason(String v)          { this.reason = v; return this; }

        public ScheduledAppointmentResponseDTO build() {
            return new ScheduledAppointmentResponseDTO(this);
        }
    }
}
