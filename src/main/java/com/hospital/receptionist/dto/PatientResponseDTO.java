package com.hospital.receptionist.dto;

import java.sql.Date;

/** One row of the patient list / search results. */
public class PatientResponseDTO {

    private final int patientId;
    private final String name;
    private final int age;
    private final String gender;
    private final String phone;
    private final String bloodGroup;
    private final String address;
    private final Date registeredOn;

    private PatientResponseDTO(Builder b) {
        this.patientId = b.patientId;
        this.name = b.name;
        this.age = b.age;
        this.gender = b.gender;
        this.phone = b.phone;
        this.bloodGroup = b.bloodGroup;
        this.address = b.address;
        this.registeredOn = b.registeredOn;
    }

    public int getPatientId()      { return patientId; }
    public String getName()        { return name; }
    public int getAge()            { return age; }
    public String getGender()      { return gender; }
    public String getPhone()       { return phone; }
    public String getBloodGroup()  { return bloodGroup; }
    public String getAddress()     { return address; }
    public Date getRegisteredOn()  { return registeredOn; }

    public static class Builder {
        private int patientId;
        private String name;
        private int age;
        private String gender;
        private String phone;
        private String bloodGroup;
        private String address;
        private Date registeredOn;

        public Builder patientId(int v)      { this.patientId = v; return this; }
        public Builder name(String v)        { this.name = v; return this; }
        public Builder age(int v)            { this.age = v; return this; }
        public Builder gender(String v)      { this.gender = v; return this; }
        public Builder phone(String v)       { this.phone = v; return this; }
        public Builder bloodGroup(String v)  { this.bloodGroup = v; return this; }
        public Builder address(String v)     { this.address = v; return this; }
        public Builder registeredOn(Date v)  { this.registeredOn = v; return this; }

        public PatientResponseDTO build() {
            return new PatientResponseDTO(this);
        }
    }
}
