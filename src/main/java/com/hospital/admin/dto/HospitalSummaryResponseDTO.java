package com.hospital.admin.dto;

/** Carries all the counts shown on the Admin "Hospital Summary" screen. */
public class HospitalSummaryResponseDTO {

    private final int totalPatients;
    private final int activeDoctors;
    private final int activeNurses;
    private final int totalActiveStaff;
    private final int todaysAppointments;
    private final int occupiedBeds;
    private final int totalBeds;
    private final int pendingPrescriptions;
    private final int lowStockMedicines;
    private final int unpaidBills;

    private HospitalSummaryResponseDTO(Builder b) {
        this.totalPatients = b.totalPatients;
        this.activeDoctors = b.activeDoctors;
        this.activeNurses = b.activeNurses;
        this.totalActiveStaff = b.totalActiveStaff;
        this.todaysAppointments = b.todaysAppointments;
        this.occupiedBeds = b.occupiedBeds;
        this.totalBeds = b.totalBeds;
        this.pendingPrescriptions = b.pendingPrescriptions;
        this.lowStockMedicines = b.lowStockMedicines;
        this.unpaidBills = b.unpaidBills;
    }

    public int getTotalPatients()        { return totalPatients; }
    public int getActiveDoctors()        { return activeDoctors; }
    public int getActiveNurses()         { return activeNurses; }
    public int getTotalActiveStaff()     { return totalActiveStaff; }
    public int getTodaysAppointments()   { return todaysAppointments; }
    public int getOccupiedBeds()         { return occupiedBeds; }
    public int getTotalBeds()            { return totalBeds; }
    public int getPendingPrescriptions() { return pendingPrescriptions; }
    public int getLowStockMedicines()    { return lowStockMedicines; }
    public int getUnpaidBills()          { return unpaidBills; }

    public static class Builder {
        private int totalPatients;
        private int activeDoctors;
        private int activeNurses;
        private int totalActiveStaff;
        private int todaysAppointments;
        private int occupiedBeds;
        private int totalBeds;
        private int pendingPrescriptions;
        private int lowStockMedicines;
        private int unpaidBills;

        public Builder totalPatients(int v)        { this.totalPatients = v; return this; }
        public Builder activeDoctors(int v)        { this.activeDoctors = v; return this; }
        public Builder activeNurses(int v)         { this.activeNurses = v; return this; }
        public Builder totalActiveStaff(int v)     { this.totalActiveStaff = v; return this; }
        public Builder todaysAppointments(int v)   { this.todaysAppointments = v; return this; }
        public Builder occupiedBeds(int v)         { this.occupiedBeds = v; return this; }
        public Builder totalBeds(int v)            { this.totalBeds = v; return this; }
        public Builder pendingPrescriptions(int v) { this.pendingPrescriptions = v; return this; }
        public Builder lowStockMedicines(int v)    { this.lowStockMedicines = v; return this; }
        public Builder unpaidBills(int v)          { this.unpaidBills = v; return this; }

        public HospitalSummaryResponseDTO build() {
            return new HospitalSummaryResponseDTO(this);
        }
    }
}
