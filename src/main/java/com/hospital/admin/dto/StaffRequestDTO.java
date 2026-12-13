package com.hospital.admin.dto;

/**
 * Carries the data the Admin types in on screen (Controller) down to the
 * Service/DAO layers, when creating a new staff account.
 *
 * Fields are private (Encapsulation) - nothing outside this class can
 * change them directly. The only way to build one of these objects is
 * through the nested Builder below.
 */
public class StaffRequestDTO {

    private final String username;
    private final String password;
    private final String role;
    private final String fullName;
    private final String phone;

    // Private constructor: only the Builder can create a StaffRequestDTO
    private StaffRequestDTO(Builder b) {
        this.username = b.username;
        this.password = b.password;
        this.role = b.role;
        this.fullName = b.fullName;
        this.phone = b.phone;
    }

    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public String getRole()      { return role; }
    public String getFullName()  { return fullName; }
    public String getPhone()     { return phone; }

    @Override
    public String toString() {
        return fullName + " (" + role + ", username=" + username + ")";
    }

    // ------------------------------------------------------------
    // Builder Pattern
    // A nested static class so it can be used as:
    //     new StaffRequestDTO.Builder().username("x").password("y")...build();
    // Each method sets one field and returns "this" (the Builder itself),
    // so calls can be chained one after another instead of one giant
    // constructor with five positional arguments that are easy to mix up.
    // ------------------------------------------------------------
    public static class Builder {
        private String username;
        private String password;
        private String role;
        private String fullName;
        private String phone;

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder role(String role) {
            this.role = role;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        // build() does basic (non-business) validation - required fields
        // must not be blank - then hands back the finished, immutable object.
        public StaffRequestDTO build() {
            if (username == null || username.isBlank()) {
                throw new IllegalStateException("username is required");
            }
            if (password == null || password.isBlank()) {
                throw new IllegalStateException("password is required");
            }
            if (fullName == null || fullName.isBlank()) {
                throw new IllegalStateException("fullName is required");
            }
            return new StaffRequestDTO(this);
        }
    }
}
