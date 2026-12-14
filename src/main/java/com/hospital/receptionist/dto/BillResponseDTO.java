package com.hospital.receptionist.dto;

import java.sql.Date;

/** One row of the bills list. */
public class BillResponseDTO {

    private final int billId;
    private final Date billDate;
    private final String patientName;
    private final double consultationCharge;
    private final double medicineCharge;
    private final double roomCharge;
    private final double totalAmount;
    private final String paymentStatus;

    private BillResponseDTO(Builder b) {
        this.billId = b.billId;
        this.billDate = b.billDate;
        this.patientName = b.patientName;
        this.consultationCharge = b.consultationCharge;
        this.medicineCharge = b.medicineCharge;
        this.roomCharge = b.roomCharge;
        this.totalAmount = b.totalAmount;
        this.paymentStatus = b.paymentStatus;
    }

    public int getBillId()                 { return billId; }
    public Date getBillDate()              { return billDate; }
    public String getPatientName()         { return patientName; }
    public double getConsultationCharge()  { return consultationCharge; }
    public double getMedicineCharge()      { return medicineCharge; }
    public double getRoomCharge()          { return roomCharge; }
    public double getTotalAmount()         { return totalAmount; }
    public String getPaymentStatus()       { return paymentStatus; }

    public static class Builder {
        private int billId;
        private Date billDate;
        private String patientName;
        private double consultationCharge;
        private double medicineCharge;
        private double roomCharge;
        private double totalAmount;
        private String paymentStatus;

        public Builder billId(int v)                { this.billId = v; return this; }
        public Builder billDate(Date v)              { this.billDate = v; return this; }
        public Builder patientName(String v)         { this.patientName = v; return this; }
        public Builder consultationCharge(double v)  { this.consultationCharge = v; return this; }
        public Builder medicineCharge(double v)      { this.medicineCharge = v; return this; }
        public Builder roomCharge(double v)          { this.roomCharge = v; return this; }
        public Builder totalAmount(double v)         { this.totalAmount = v; return this; }
        public Builder paymentStatus(String v)       { this.paymentStatus = v; return this; }

        public BillResponseDTO build() {
            return new BillResponseDTO(this);
        }
    }
}
