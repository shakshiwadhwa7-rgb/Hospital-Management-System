package com.hospital.util;

/** Every SQL string used by the Doctor module, kept in one place. */
public final class DoctorQueries {

    private DoctorQueries() {
    }

    public static final String GET_DOCTOR_ID =
            "SELECT doctor_id FROM doctors WHERE user_id = ?";

    public static final String VIEW_APPOINTMENTS_ALL =
            "SELECT a.appointment_id, a.appointment_date, a.appointment_time, "
          + "p.patient_id, p.name, p.age, p.gender, a.reason, a.status "
          + "FROM appointments a JOIN patients p ON a.patient_id = p.patient_id "
          + "WHERE a.doctor_id = ? "
          + "ORDER BY a.appointment_date DESC, a.appointment_time";

    public static final String VIEW_APPOINTMENTS_TODAY =
            "SELECT a.appointment_id, a.appointment_date, a.appointment_time, "
          + "p.patient_id, p.name, p.age, p.gender, a.reason, a.status "
          + "FROM appointments a JOIN patients p ON a.patient_id = p.patient_id "
          + "WHERE a.doctor_id = ? AND a.appointment_date = CURRENT_DATE "
          + "ORDER BY a.appointment_date DESC, a.appointment_time";

    public static final String GET_PATIENT_DETAILS =
            "SELECT * FROM patients WHERE patient_id = ?";

    public static final String GET_PATIENT_VISITS =
            "SELECT a.appointment_date, u.full_name AS doctor, a.reason, a.status "
          + "FROM appointments a "
          + "JOIN doctors d ON a.doctor_id = d.doctor_id "
          + "JOIN users u ON d.user_id = u.user_id "
          + "WHERE a.patient_id = ? ORDER BY a.appointment_date DESC";

    public static final String GET_PATIENT_PRESCRIPTIONS =
            "SELECT pr.prescription_id, pr.created_on, pr.diagnosis, pr.notes, pr.status, "
          + "GROUP_CONCAT(CONCAT(m.name, ' x', pi.quantity, ' (', pi.dosage, ')') SEPARATOR ', ') AS medicines "
          + "FROM prescriptions pr "
          + "LEFT JOIN prescription_items pi ON pr.prescription_id = pi.prescription_id "
          + "LEFT JOIN medicines m ON pi.medicine_id = m.medicine_id "
          + "WHERE pr.patient_id = ? "
          + "GROUP BY pr.prescription_id ORDER BY pr.created_on DESC";

    public static final String GET_SCHEDULED_APPOINTMENT_PATIENT =
            "SELECT patient_id FROM appointments "
          + "WHERE appointment_id = ? AND doctor_id = ? AND status = 'SCHEDULED'";

    public static final String VIEW_MEDICINES =
            "SELECT medicine_id, name, stock_qty FROM medicines ORDER BY medicine_id";

    public static final String MEDICINE_EXISTS =
            "SELECT 1 FROM medicines WHERE medicine_id = ?";

    public static final String INSERT_PRESCRIPTION =
            "INSERT INTO prescriptions (appointment_id, patient_id, doctor_id, diagnosis, notes) "
          + "VALUES (?, ?, ?, ?, ?)";

    public static final String INSERT_PRESCRIPTION_ITEM =
            "INSERT INTO prescription_items (prescription_id, medicine_id, quantity, dosage) "
          + "VALUES (?, ?, ?, ?)";

    public static final String MARK_APPOINTMENT_COMPLETED_BY_PRESCRIPTION =
            "UPDATE appointments SET status = 'COMPLETED' WHERE appointment_id = ?";

    public static final String MARK_COMPLETED =
            "UPDATE appointments SET status = 'COMPLETED' "
          + "WHERE appointment_id = ? AND doctor_id = ? AND status = 'SCHEDULED'";
}
