package com.hospital.receptionist.dto;

/** Carries the data entered to register a new patient. Built via the nested Builder. */
public class PatientRequestDTO {

    private final String name;
    private final int age;
    private final String gender;
    private final String phone;
    private final String address;
    private final String bloodGroup;

    private PatientRequestDTO(Builder b) {
        this.name = b.name;
        this.age = b.age;
        this.gender = b.gender;
        this.phone = b.phone;
        this.address = b.address;
        this.bloodGroup = b.bloodGroup;
    }

    public String getName()       { return name; }
    public int getAge()           { return age; }
    public String getGender()     { return gender; }
    public String getPhone()      { return phone; }
    public String getAddress()    { return address; }
    public String getBloodGroup() { return bloodGroup; }

    public static class Builder {
        private String name;
        private int age;
        private String gender;
        private String phone;
        private String address;
        private String bloodGroup;

        public Builder name(String v)       { this.name = v; return this; }
        public Builder age(int v)           { this.age = v; return this; }
        public Builder gender(String v)     { this.gender = v; return this; }
        public Builder phone(String v)      { this.phone = v; return this; }
        public Builder address(String v)    { this.address = v; return this; }
        public Builder bloodGroup(String v) { this.bloodGroup = v; return this; }

        public PatientRequestDTO build() {
            if (name == null || name.isBlank()) {
                throw new IllegalStateException("name is required");
            }
            return new PatientRequestDTO(this);
        }
    }
}
