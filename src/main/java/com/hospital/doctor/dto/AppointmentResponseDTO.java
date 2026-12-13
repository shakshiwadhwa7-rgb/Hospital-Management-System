package com.hospital.doctor.dto;

import java.sql.Date;

/** One row of a doctor's appointment list. */
public class AppointmentResponseDTO {

    private final int appointmentId;
    private final Date appointmentDate;
    private final String appointmentTime;
    private final int patientId;
    private final String patientName;
    private final int age;
    private final String gender;
    private final String reason;
    private final String status;

    private AppointmentResponseDTO(Builder b) {
        this.appointmentId = b.appointmentId;
        this.appointmentDate = b.appointmentDate;
        this.appointmentTime = b.appointmentTime;
        this.patientId = b.patientId;
        this.patientName = b.patientName;
        this.age = b.age;
        this.gender = b.gender;
        this.reason = b.reason;
        this.status = b.status;
    }

    public int getAppointmentId()      { return appointmentId; }
    public Date getAppointmentDate()   { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public int getPatientId()          { return patientId; }
    public String getPatientName()     { return patientName; }
    public int getAge()                { return age; }
    public String getGender()          { return gender; }
    public String getReason()          { return reason; }
    public String getStatus()          { return status; }

    public static class Builder {
        private int appointmentId;
        private Date appointmentDate;
        private String appointmentTime;
        private int patientId;
        private String patientName;
        private int age;
        private String gender;
        private String reason;
        private String status;

        public Builder appointmentId(int v)      { this.appointmentId = v; return this; }
        public Builder appointmentDate(Date v)   { this.appointmentDate = v; return this; }
        public Builder appointmentTime(String v) { this.appointmentTime = v; return this; }
        public Builder patientId(int v)          { this.patientId = v; return this; }
        public Builder patientName(String v)     { this.patientName = v; return this; }
        public Builder age(int v)                { this.age = v; return this; }
        public Builder gender(String v)          { this.gender = v; return this; }
        public Builder reason(String v)          { this.reason = v; return this; }
        public Builder status(String v)          { this.status = v; return this; }

        public AppointmentResponseDTO build() {
            return new AppointmentResponseDTO(this);
        }
    }
}
