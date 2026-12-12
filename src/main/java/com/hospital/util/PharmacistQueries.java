package com.hospital.util;

/** Every SQL string used by the Pharmacist module, kept in one place. */
public final class PharmacistQueries {

    private PharmacistQueries() {
    }

    public static final String VIEW_PENDING_PRESCRIPTIONS =
            "SELECT pr.prescription_id, pr.created_on, p.name AS patient, "
          + "u.full_name AS doctor, pr.diagnosis, "
          + "GROUP_CONCAT(CONCAT(m.name, ' x', pi.quantity) SEPARATOR ', ') AS medicines "
          + "FROM prescriptions pr "
          + "JOIN patients p ON pr.patient_id = p.patient_id "
          + "JOIN doctors d ON pr.doctor_id = d.doctor_id "
          + "JOIN users u ON d.user_id = u.user_id "
          + "LEFT JOIN prescription_items pi ON pr.prescription_id = pi.prescription_id "
          + "LEFT JOIN medicines m ON pi.medicine_id = m.medicine_id "
          + "WHERE pr.status = 'PENDING' "
          + "GROUP BY pr.prescription_id ORDER BY pr.created_on, pr.prescription_id";

    public static final String CHECK_PRESCRIPTION =
            "SELECT m.medicine_id, m.name, pi.quantity, pi.dosage, m.stock_qty, m.price, m.expiry_date "
          + "FROM prescriptions pr "
          + "JOIN prescription_items pi ON pr.prescription_id = pi.prescription_id "
          + "JOIN medicines m ON pi.medicine_id = m.medicine_id "
          + "WHERE pr.prescription_id = ? AND pr.status = 'PENDING'";

    public static final String DISPENSE_GET_ITEMS =
            "SELECT medicine_id, quantity FROM prescription_items WHERE prescription_id = ?";

    // "AND stock_qty >= ?" makes sure stock never goes below zero
    public static final String DISPENSE_REDUCE_STOCK =
            "UPDATE medicines SET stock_qty = stock_qty - ? "
          + "WHERE medicine_id = ? AND stock_qty >= ?";

    public static final String DISPENSE_MARK_STATUS =
            "UPDATE prescriptions SET status = 'DISPENSED' "
          + "WHERE prescription_id = ? AND status = 'PENDING'";

    public static final String ADD_MEDICINE =
            "INSERT INTO medicines (name, manufacturer, price, stock_qty, expiry_date) "
          + "VALUES (?, ?, ?, ?, ?)";

    public static final String ADD_STOCK =
            "UPDATE medicines SET stock_qty = stock_qty + ? WHERE medicine_id = ?";

    public static final String VIEW_MEDICINES_ALL =
            "SELECT * FROM medicines ORDER BY medicine_id";

    public static final String VIEW_MEDICINES_ALERTS =
            "SELECT * FROM medicines "
          + "WHERE stock_qty < ? OR expiry_date <= DATE_ADD(CURRENT_DATE, INTERVAL ? DAY) "
          + "ORDER BY medicine_id";
}
