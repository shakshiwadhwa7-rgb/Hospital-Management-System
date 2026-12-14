package com.hospital.pharmacist.dto;

import java.time.LocalDate;

/** Carries the data entered to add a new medicine. */
public class MedicineRequestDTO {

    private final String name;
    private final String manufacturer;
    private final double price;
    private final int stock;
    private final LocalDate expiry;

    private MedicineRequestDTO(Builder b) {
        this.name = b.name;
        this.manufacturer = b.manufacturer;
        this.price = b.price;
        this.stock = b.stock;
        this.expiry = b.expiry;
    }

    public String getName()          { return name; }
    public String getManufacturer()  { return manufacturer; }
    public double getPrice()         { return price; }
    public int getStock()            { return stock; }
    public LocalDate getExpiry()     { return expiry; }

    public static class Builder {
        private String name;
        private String manufacturer;
        private double price;
        private int stock;
        private LocalDate expiry;

        public Builder name(String v)         { this.name = v; return this; }
        public Builder manufacturer(String v) { this.manufacturer = v; return this; }
        public Builder price(double v)        { this.price = v; return this; }
        public Builder stock(int v)           { this.stock = v; return this; }
        public Builder expiry(LocalDate v)    { this.expiry = v; return this; }

        public MedicineRequestDTO build() {
            if (name == null || name.isBlank()) {
                throw new IllegalStateException("name is required");
            }
            if (expiry == null) {
                throw new IllegalStateException("expiry is required");
            }
            return new MedicineRequestDTO(this);
        }
    }
}
