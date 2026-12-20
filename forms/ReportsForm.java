package forms;

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsForm extends JFrame {
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Appointment ID", "Patient", "Doctor", "Date", "Time",
                     "Appointment Status", "Consultation Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public ReportsForm() {
        setTitle("Clinic Reports");
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JTable table = new JTable(model);
        JButton refresh = new JButton("Refresh Report");
        refresh.addActionListener(e -> loadReport());
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(refresh, BorderLayout.SOUTH);
        loadReport();
    }

    private void loadReport() {
        model.setRowCount(0);
        String sql = "SELECT a.appointment_id, p.full_name, d.full_name, " +
            "a.appointment_date, a.appointment_time, a.status, " +
            "COALESCE(c.status, 'No consultation') " +
            "FROM appointments a JOIN patients p ON a.patient_id=p.patient_id " +
            "JOIN doctors d ON a.doctor_id=d.doctor_id " +
            "LEFT JOIN consultations c ON a.appointment_id=c.appointment_id " +
            "ORDER BY a.appointment_date DESC";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getDate(4), rs.getTime(5), rs.getString(6), rs.getString(7)
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Report error: " + ex.getMessage());
        }
    }
}
