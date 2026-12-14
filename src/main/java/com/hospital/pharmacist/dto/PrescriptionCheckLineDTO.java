package com.hospital.pharmacist.dto;

/** One medicine line shown while checking a prescription before dispensing. */
public class PrescriptionCheckLineDTO {

    private final String medicineName;
    private final int quantity;
    private final String dosage;
    private final int stockQty;
    private final double amount;
    private final String check; // "OK", "EXPIRED", "LOW STOCK"

    private PrescriptionCheckLineDTO(Builder b) {
        this.medicineName = b.medicineName;
        this.quantity = b.quantity;
        this.dosage = b.dosage;
        this.stockQty = b.stockQty;
        this.amount = b.amount;
        this.check = b.check;
    }

    public String getMedicineName() { return medicineName; }
    public int getQuantity()        { return quantity; }
    public String getDosage()       { return dosage; }
    public int getStockQty()        { return stockQty; }
    public double getAmount()       { return amount; }
    public String getCheck()        { return check; }

    public static class Builder {
        private String medicineName;
        private int quantity;
        private String dosage;
        private int stockQty;
        private double amount;
        private String check;

        public Builder medicineName(String v) { this.medicineName = v; return this; }
        public Builder quantity(int v)        { this.quantity = v; return this; }
        public Builder dosage(String v)       { this.dosage = v; return this; }
        public Builder stockQty(int v)        { this.stockQty = v; return this; }
        public Builder amount(double v)       { this.amount = v; return this; }
        public Builder check(String v)        { this.check = v; return this; }

        public PrescriptionCheckLineDTO build() {
            return new PrescriptionCheckLineDTO(this);
        }
    }
}
