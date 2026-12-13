package com.hospital.admin.dto;

/**
 * Carries one row of the "users" table back out of the database, for the
 * Admin's "View All Staff" screen. Built by AdminDAOImpl while reading the
 * ResultSet, one object per row, using the Builder below.
 */
public class StaffResponseDTO {

    private final int userId;
    private final String username;
    private final String role;
    private final String fullName;
    private final String phone;
    private final boolean active;

    private StaffResponseDTO(Builder b) {
        this.userId = b.userId;
        this.username = b.username;
        this.role = b.role;
        this.fullName = b.fullName;
        this.phone = b.phone;
        this.active = b.active;
    }

    public int getUserId()      { return userId; }
    public String getUsername() { return username; }
    public String getRole()     { return role; }
    public String getFullName() { return fullName; }
    public String getPhone()    { return phone; }
    public boolean isActive()   { return active; }

    public static class Builder {
        private int userId;
        private String username;
        private String role;
        private String fullName;
        private String phone;
        private boolean active;

        public Builder userId(int userId)       { this.userId = userId; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder role(String role)        { this.role = role; return this; }
        public Builder fullName(String fullName) { this.fullName = fullName; return this; }
        public Builder phone(String phone)      { this.phone = phone; return this; }
        public Builder active(boolean active)   { this.active = active; return this; }

        public StaffResponseDTO build() {
            return new StaffResponseDTO(this);
        }
    }
}
