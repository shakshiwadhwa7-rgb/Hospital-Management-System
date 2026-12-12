package com.hospital.receptionist.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Carries the data entered to book a new appointment. */
public class AppointmentRequestDTO {

    private final int patientId;
    private final int doctorId;
    private final LocalDate date;
    private final LocalTime time;
    private final String reason;

    private AppointmentRequestDTO(Builder b) {
        this.patientId = b.patientId;
        this.doctorId = b.doctorId;
        this.date = b.date;
        this.time = b.time;
        this.reason = b.reason;
    }

    public int getPatientId()   { return patientId; }
    public int getDoctorId()    { return doctorId; }
    public LocalDate getDate()  { return date; }
    public LocalTime getTime()  { return time; }
    public String getReason()   { return reason; }

    public static class Builder {
        private int patientId;
        private int doctorId;
        private LocalDate date;
        private LocalTime time;
        private String reason;

        public Builder patientId(int v)   { this.patientId = v; return this; }
        public Builder doctorId(int v)    { this.doctorId = v; return this; }
        public Builder date(LocalDate v)  { this.date = v; return this; }
        public Builder time(LocalTime v)  { this.time = v; return this; }
        public Builder reason(String v)   { this.reason = v; return this; }

        public AppointmentRequestDTO build() {
            if (date == null || time == null) {
                throw new IllegalStateException("date and time are required");
            }
            return new AppointmentRequestDTO(this);
        }
    }
}
