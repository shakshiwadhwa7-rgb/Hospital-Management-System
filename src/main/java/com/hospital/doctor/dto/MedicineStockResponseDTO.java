package com.hospital.doctor.dto;

/** One row of the medicine list shown while writing a prescription. */
public class MedicineStockResponseDTO {

    private final int medicineId;
    private final String name;
    private final int stockQty;

    private MedicineStockResponseDTO(Builder b) {
        this.medicineId = b.medicineId;
        this.name = b.name;
        this.stockQty = b.stockQty;
    }

    public int getMedicineId() { return medicineId; }
    public String getName()    { return name; }
    public int getStockQty()   { return stockQty; }

    public static class Builder {
        private int medicineId;
        private String name;
        private int stockQty;

        public Builder medicineId(int v) { this.medicineId = v; return this; }
        public Builder name(String v)    { this.name = v; return this; }
        public Builder stockQty(int v)   { this.stockQty = v; return this; }

        public MedicineStockResponseDTO build() {
            return new MedicineStockResponseDTO(this);
        }
    }
}
