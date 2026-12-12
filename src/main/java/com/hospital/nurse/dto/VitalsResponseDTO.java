package com.hospital.nurse.dto;

/** One row of a patient's vitals history. */
public class VitalsResponseDTO {

    private final String recordedAt;
    private final String bp;
    private final double temperature;
    private final int pulse;
    private final String nurseName;

    private VitalsResponseDTO(Builder b) {
        this.recordedAt = b.recordedAt;
        this.bp = b.bp;
        this.temperature = b.temperature;
        this.pulse = b.pulse;
        this.nurseName = b.nurseName;
    }

    public String getRecordedAt()  { return recordedAt; }
    public String getBp()          { return bp; }
    public double getTemperature() { return temperature; }
    public int getPulse()          { return pulse; }
    public String getNurseName()   { return nurseName; }

    public static class Builder {
        private String recordedAt;
        private String bp;
        private double temperature;
        private int pulse;
        private String nurseName;

        public Builder recordedAt(String v)  { this.recordedAt = v; return this; }
        public Builder bp(String v)          { this.bp = v; return this; }
        public Builder temperature(double v) { this.temperature = v; return this; }
        public Builder pulse(int v)          { this.pulse = v; return this; }
        public Builder nurseName(String v)   { this.nurseName = v; return this; }

        public VitalsResponseDTO build() {
            return new VitalsResponseDTO(this);
        }
    }
}
