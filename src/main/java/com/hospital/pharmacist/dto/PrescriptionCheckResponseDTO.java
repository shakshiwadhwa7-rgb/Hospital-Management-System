package com.hospital.pharmacist.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Result of checking a prescription before dispensing. */
public class PrescriptionCheckResponseDTO {

    public static final int NOT_FOUND = 0;
    public static final int OK = 1;
    public static final int PROBLEM = -1;

    private final int status;
    private final List<PrescriptionCheckLineDTO> lines;
    private final double total;

    private PrescriptionCheckResponseDTO(Builder b) {
        this.status = b.status;
        this.lines = Collections.unmodifiableList(new ArrayList<>(b.lines));
        this.total = b.total;
    }

    public int getStatus()                           { return status; }
    public List<PrescriptionCheckLineDTO> getLines()  { return lines; }
    public double getTotal()                          { return total; }

    public static class Builder {
        private int status;
        private final List<PrescriptionCheckLineDTO> lines = new ArrayList<>();
        private double total;

        public Builder status(int v) { this.status = v; return this; }
        public Builder addLine(PrescriptionCheckLineDTO line) { this.lines.add(line); return this; }
        public Builder total(double v) { this.total = v; return this; }

        public PrescriptionCheckResponseDTO build() {
            return new PrescriptionCheckResponseDTO(this);
        }
    }
}
