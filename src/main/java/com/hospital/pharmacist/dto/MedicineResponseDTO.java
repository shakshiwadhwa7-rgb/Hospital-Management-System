package com.hospital.pharmacist.dto;

import java.sql.Date;

/** One row of the medicine list, with low-stock / expiry alert worked out. */
public class MedicineResponseDTO {

    private final int medicineId;
    private final String name;
    private final String manufacturer;
    private final double price;
    private final int stockQty;
    private final Date expiryDate;
    private final String alert; // "-", "LOW STOCK", "EXPIRING SOON", "EXPIRED"

    private MedicineResponseDTO(Builder b) {
        this.medicineId = b.medicineId;
        this.name = b.name;
        this.manufacturer = b.manufacturer;
        this.price = b.price;
        this.stockQty = b.stockQty;
        this.expiryDate = b.expiryDate;
        this.alert = b.alert;
    }

    public int getMedicineId()      { return medicineId; }
    public String getName()         { return name; }
    public String getManufacturer() { return manufacturer; }
    public double getPrice()        { return price; }
    public int getStockQty()        { return stockQty; }
    public Date getExpiryDate()     { return expiryDate; }
    public String getAlert()        { return alert; }

    public static class Builder {
        private int medicineId;
        private String name;
        private String manufacturer;
        private double price;
        private int stockQty;
        private Date expiryDate;
        private String alert;

        public Builder medicineId(int v)      { this.medicineId = v; return this; }
        public Builder name(String v)         { this.name = v; return this; }
        public Builder manufacturer(String v) { this.manufacturer = v; return this; }
        public Builder price(double v)        { this.price = v; return this; }
        public Builder stockQty(int v)        { this.stockQty = v; return this; }
        public Builder expiryDate(Date v)     { this.expiryDate = v; return this; }
        public Builder alert(String v)        { this.alert = v; return this; }

        public MedicineResponseDTO build() {
            return new MedicineResponseDTO(this);
        }
    }
}
