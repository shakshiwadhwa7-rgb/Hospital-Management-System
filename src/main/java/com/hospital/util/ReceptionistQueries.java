package com.hospital.util;

/** Every SQL string used by the Receptionist module, kept in one place. */
public final class ReceptionistQueries {

    private ReceptionistQueries() {
    }

    public static final String REGISTER_PATIENT =
            "INSERT INTO patients (name, age, gender, phone, address, blood_group) "
          + "VALUES (?, ?, ?, ?, ?, ?)";

    public static final String VIEW_PATIENTS_ALL =
            "SELECT * FROM patients ORDER BY patient_id";

    public static final String VIEW_PATIENTS_SEARCH =
            "SELECT * FROM patients WHERE name LIKE ? OR phone LIKE ? ORDER BY patient_id";

    public static final String GET_PATIENT_NAME =
            "SELECT name FROM patients WHERE patient_id = ?";

    public static final String VIEW_ACTIVE_DOCTORS =
            "SELECT d.doctor_id, u.full_name, d.specialization, d.consultation_fee "
          + "FROM doctors d JOIN users u ON d.user_id = u.user_id "
          + "WHERE u.is_active = TRUE ORDER BY d.doctor_id";

    public static final String IS_ACTIVE_DOCTOR =
            "SELECT 1 FROM doctors d JOIN users u ON d.user_id = u.user_id "
          + "WHERE d.doctor_id = ? AND u.is_active = TRUE";

    public static final String IS_SLOT_TAKEN =
            "SELECT 1 FROM appointments WHERE doctor_id = ? AND appointment_date = ? "
          + "AND appointment_time = ? AND status = 'SCHEDULED'";

    public static final String BOOK_APPOINTMENT =
            "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason) "
          + "VALUES (?, ?, ?, ?, ?)";

    public static final String VIEW_SCHEDULED_APPOINTMENTS =
            "SELECT a.appointment_id, a.appointment_date, a.appointment_time, "
          + "p.name AS patient, u.full_name AS doctor, a.reason "
          + "FROM appointments a "
          + "JOIN patients p ON a.patient_id = p.patient_id "
          + "JOIN doctors d ON a.doctor_id = d.doctor_id "
          + "JOIN users u ON d.user_id = u.user_id "
          + "WHERE a.status = 'SCHEDULED' "
          + "ORDER BY a.appointment_date, a.appointment_time";

    public static final String CANCEL_APPOINTMENT =
            "UPDATE appointments SET status = 'CANCELLED' "
          + "WHERE appointment_id = ? AND status = 'SCHEDULED'";

    public static final String UNBILLED_CONSULTATION =
            "SELECT COALESCE(SUM(d.consultation_fee), 0) "
          + "FROM appointments a JOIN doctors d ON a.doctor_id = d.doctor_id "
          + "WHERE a.patient_id = ? AND a.status = 'COMPLETED' "
          + "AND a.appointment_date > COALESCE("
          + "  (SELECT MAX(bill_date) FROM bills WHERE patient_id = ?), '1900-01-01')";

    public static final String UNBILLED_MEDICINES =
            "SELECT COALESCE(SUM(pi.quantity * m.price), 0) "
          + "FROM prescriptions pr "
          + "JOIN prescription_items pi ON pr.prescription_id = pi.prescription_id "
          + "JOIN medicines m ON pi.medicine_id = m.medicine_id "
          + "WHERE pr.patient_id = ? AND pr.status = 'DISPENSED' "
          + "AND pr.created_on > COALESCE("
          + "  (SELECT MAX(bill_date) FROM bills WHERE patient_id = ?), '1900-01-01')";

    public static final String SAVE_BILL =
            "INSERT INTO bills (patient_id, consultation_charge, medicine_charge, "
          + "room_charge, total_amount, payment_status) VALUES (?, ?, ?, ?, ?, ?)";

    public static final String VIEW_BILLS =
            "SELECT b.bill_id, b.bill_date, p.name, b.consultation_charge, "
          + "b.medicine_charge, b.room_charge, b.total_amount, b.payment_status "
          + "FROM bills b JOIN patients p ON b.patient_id = p.patient_id "
          + "ORDER BY b.payment_status DESC, b.bill_id DESC";

    public static final String MARK_BILL_PAID =
            "UPDATE bills SET payment_status = 'PAID' "
          + "WHERE bill_id = ? AND payment_status = 'UNPAID'";
}
