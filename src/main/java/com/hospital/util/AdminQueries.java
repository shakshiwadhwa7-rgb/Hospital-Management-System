package com.hospital.util;

/**
 * Every SQL string used by the Admin module, kept in one place.
 * DAO classes only refer to these constants - they never type raw SQL
 * inline, so one query is never scattered across many files.
 */
public final class AdminQueries {

    private AdminQueries() {
        // constants-only class, never instantiated
    }

    public static final String VIEW_ALL_STAFF =
            "SELECT user_id, username, role, full_name, phone, is_active "
          + "FROM users ORDER BY role, user_id";

    public static final String ADD_STAFF =
            "INSERT INTO users (username, password, role, full_name, phone) "
          + "VALUES (?, ?, ?, ?, ?)";

    public static final String DEACTIVATE_STAFF =
            "UPDATE users SET is_active = FALSE "
          + "WHERE user_id = ? AND role <> 'ADMIN' AND is_active = TRUE";

    public static final String VIEW_DOCTORS_WITHOUT_DETAILS =
            "SELECT u.user_id, u.username, u.full_name "
          + "FROM users u LEFT JOIN doctors d ON u.user_id = d.user_id "
          + "WHERE u.role = 'DOCTOR' AND d.doctor_id IS NULL";

    public static final String IS_DOCTOR_WITHOUT_DETAILS =
            "SELECT u.user_id FROM users u "
          + "LEFT JOIN doctors d ON u.user_id = d.user_id "
          + "WHERE u.user_id = ? AND u.role = 'DOCTOR' AND d.doctor_id IS NULL";

    public static final String ADD_DOCTOR_DETAILS =
            "INSERT INTO doctors (user_id, specialization, consultation_fee) VALUES (?, ?, ?)";

    public static final String VIEW_ALL_DOCTORS =
            "SELECT d.doctor_id, u.full_name, d.specialization, d.consultation_fee, "
          + "u.phone, u.is_active "
          + "FROM doctors d JOIN users u ON d.user_id = u.user_id "
          + "ORDER BY d.doctor_id";

    public static final String COUNT_PATIENTS =
            "SELECT COUNT(*) FROM patients";
    public static final String COUNT_ACTIVE_DOCTORS =
            "SELECT COUNT(*) FROM users WHERE role = 'DOCTOR' AND is_active = TRUE";
    public static final String COUNT_ACTIVE_NURSES =
            "SELECT COUNT(*) FROM users WHERE role = 'NURSE' AND is_active = TRUE";
    public static final String COUNT_ACTIVE_STAFF =
            "SELECT COUNT(*) FROM users WHERE is_active = TRUE";
    public static final String COUNT_TODAYS_APPOINTMENTS =
            "SELECT COUNT(*) FROM appointments WHERE appointment_date = CURRENT_DATE";
    public static final String COUNT_OCCUPIED_BEDS =
            "SELECT COUNT(*) FROM beds WHERE is_occupied = TRUE";
    public static final String COUNT_ALL_BEDS =
            "SELECT COUNT(*) FROM beds";
    public static final String COUNT_PENDING_PRESCRIPTIONS =
            "SELECT COUNT(*) FROM prescriptions WHERE status = 'PENDING'";
    public static final String COUNT_LOW_STOCK_MEDICINES =
            "SELECT COUNT(*) FROM medicines WHERE stock_qty < 50";
    public static final String COUNT_UNPAID_BILLS =
            "SELECT COUNT(*) FROM bills WHERE payment_status = 'UNPAID'";
}
