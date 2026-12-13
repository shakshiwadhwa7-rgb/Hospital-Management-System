package com.hospital.doctor.dto;

/** One medicine line inside a prescription being written. */
public class PrescriptionItemDTO {

    private final int medicineId;
    private final int quantity;
    private final String dosage;

    private PrescriptionItemDTO(Builder b) {
        this.medicineId = b.medicineId;
        this.quantity = b.quantity;
        this.dosage = b.dosage;
    }

    public int getMedicineId() { return medicineId; }
    public int getQuantity()   { return quantity; }
    public String getDosage()  { return dosage; }

    public static class Builder {
        private int medicineId;
        private int quantity;
        private String dosage;

        public Builder medicineId(int v) { this.medicineId = v; return this; }
        public Builder quantity(int v)   { this.quantity = v; return this; }
        public Builder dosage(String v)  { this.dosage = v; return this; }

        public PrescriptionItemDTO build() {
            if (quantity <= 0) {
                throw new IllegalStateException("quantity must be more than 0");
            }
            return new PrescriptionItemDTO(this);
        }
    }
}
