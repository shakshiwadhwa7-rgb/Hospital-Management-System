package com.hospital.doctor.dto;

/** Basic patient details shown at the top of "View Patient History". */
public class PatientDetailsResponseDTO {

    private final String name;
    private final int age;
    private final String gender;
    private final String bloodGroup;
    private final String phone;

    private PatientDetailsResponseDTO(Builder b) {
        this.name = b.name;
        this.age = b.age;
        this.gender = b.gender;
        this.bloodGroup = b.bloodGroup;
        this.phone = b.phone;
    }

    public String getName()       { return name; }
    public int getAge()           { return age; }
    public String getGender()     { return gender; }
    public String getBloodGroup() { return bloodGroup; }
    public String getPhone()      { return phone; }

    public static class Builder {
        private String name;
        private int age;
        private String gender;
        private String bloodGroup;
        private String phone;

        public Builder name(String v)       { this.name = v; return this; }
        public Builder age(int v)           { this.age = v; return this; }
        public Builder gender(String v)     { this.gender = v; return this; }
        public Builder bloodGroup(String v) { this.bloodGroup = v; return this; }
        public Builder phone(String v)      { this.phone = v; return this; }

        public PatientDetailsResponseDTO build() {
            return new PatientDetailsResponseDTO(this);
        }
    }
}
