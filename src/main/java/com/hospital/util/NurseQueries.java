package com.hospital.util;

/** Every SQL string used by the Nurse module, kept in one place. */
public final class NurseQueries {

    private NurseQueries() {
    }

    public static final String VIEW_BEDS_ALL =
            "SELECT b.bed_id, b.ward_name, b.bed_number, b.charge_per_day, "
          + "b.is_occupied, p.name, b.admitted_on "
          + "FROM beds b LEFT JOIN patients p ON b.patient_id = p.patient_id "
          + "ORDER BY b.ward_name, b.bed_number";

    public static final String VIEW_BEDS_FREE =
            "SELECT b.bed_id, b.ward_name, b.bed_number, b.charge_per_day, "
          + "b.is_occupied, p.name, b.admitted_on "
          + "FROM beds b LEFT JOIN patients p ON b.patient_id = p.patient_id "
          + "WHERE b.is_occupied = FALSE "
          + "ORDER BY b.ward_name, b.bed_number";

    public static final String VIEW_OCCUPIED_BEDS =
            "SELECT b.bed_id, b.ward_name, b.bed_number, p.patient_id, p.name, b.admitted_on "
          + "FROM beds b JOIN patients p ON b.patient_id = p.patient_id "
          + "WHERE b.is_occupied = TRUE ORDER BY b.ward_name, b.bed_number";

    public static final String GET_PATIENT_NAME =
            "SELECT name FROM patients WHERE patient_id = ?";

    public static final String PATIENT_HAS_BED =
            "SELECT 1 FROM beds WHERE patient_id = ? AND is_occupied = TRUE";

    public static final String ALLOT_BED =
            "UPDATE beds SET is_occupied = TRUE, patient_id = ?, admitted_on = CURRENT_DATE "
          + "WHERE bed_id = ? AND is_occupied = FALSE";

    public static final String DISCHARGE_SELECT =
            "SELECT p.name, b.charge_per_day, "
          + "DATEDIFF(CURRENT_DATE, b.admitted_on) + 1 AS days "
          + "FROM beds b JOIN patients p ON b.patient_id = p.patient_id "
          + "WHERE b.bed_id = ? AND b.is_occupied = TRUE";

    public static final String DISCHARGE_UPDATE =
            "UPDATE beds SET is_occupied = FALSE, patient_id = NULL, admitted_on = NULL "
          + "WHERE bed_id = ?";

    public static final String RECORD_VITALS =
            "INSERT INTO vitals (patient_id, nurse_id, bp, temperature, pulse) "
          + "VALUES (?, ?, ?, ?, ?)";

    public static final String VIEW_VITALS =
            "SELECT v.recorded_at, v.bp, v.temperature, v.pulse, u.full_name AS nurse "
          + "FROM vitals v JOIN users u ON v.nurse_id = u.user_id "
          + "WHERE v.patient_id = ? ORDER BY v.recorded_at DESC, v.vital_id DESC";
}
