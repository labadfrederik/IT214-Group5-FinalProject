package forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import database.DBConnection;

public class PatientsForm extends JFrame {
    private JTextField txtId, txtName, txtAge, txtGender, txtAddress, txtContact, txtSearch;
    private JTable table;
    private DefaultTableModel model;

    public PatientsForm() {
        setTitle("Clinic Management System - Patients");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("PATIENT MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        txtId = new JTextField();
        txtId.setEditable(false);
        txtName = new JTextField();
        txtAge = new JTextField();
        txtGender = new JTextField();
        txtAddress = new JTextField();
        txtContact = new JTextField();

        form.add(new JLabel("Patient ID (auto-generated):"));
        form.add(txtId);
        form.add(new JLabel("Full Name:"));
        form.add(txtName);
        form.add(new JLabel("Age:"));
        form.add(txtAge);
        form.add(new JLabel("Gender:"));
        form.add(txtGender);
        form.add(new JLabel("Address:"));
        form.add(txtAddress);
        form.add(new JLabel("Contact:"));
        form.add(txtContact);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(25);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");
        searchPanel.add(new JLabel("Search by name:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        model = new DefaultTableModel(
            new String[]{"ID", "Full Name", "Age", "Gender", "Address", "Contact"}, 0
        ) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(top, BorderLayout.NORTH);
        center.add(searchPanel, BorderLayout.CENTER);
        center.add(new JScrollPane(table), BorderLayout.SOUTH);

        // Give the table the remaining space.
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top,
            new JPanel(new BorderLayout(8, 8)) {{
                add(searchPanel, BorderLayout.NORTH);
                add(new JScrollPane(table), BorderLayout.CENTER);
            }});
        split.setResizeWeight(0.42);
        main.add(split, BorderLayout.CENTER);
        setContentPane(main);

        btnAdd.addActionListener(e -> addPatient());
        btnUpdate.addActionListener(e -> updatePatient());
        btnDelete.addActionListener(e -> deletePatient());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> loadPatients(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadPatients("");
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtAge.setText(model.getValueAt(row, 2).toString());
                txtGender.setText(model.getValueAt(row, 3).toString());
                txtAddress.setText(model.getValueAt(row, 4).toString());
                txtContact.setText(model.getValueAt(row, 5).toString());
            }
        });

        loadPatients("");
    }

    private void addPatient() {
        if (!validateFields()) return;
        String sql = "INSERT INTO patients (full_name, age, gender, address, contact) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setInt(2, Integer.parseInt(txtAge.getText().trim()));
            ps.setString(3, txtGender.getText().trim());
            ps.setString(4, txtAddress.getText().trim());
            ps.setString(5, txtContact.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient added successfully.");
            clearFields();
            loadPatients("");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void updatePatient() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table first.");
            return;
        }
        if (!validateFields()) return;
        String sql = "UPDATE patients SET full_name=?, age=?, gender=?, address=?, contact=? WHERE patient_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setInt(2, Integer.parseInt(txtAge.getText().trim()));
            ps.setString(3, txtGender.getText().trim());
            ps.setString(4, txtAddress.getText().trim());
            ps.setString(5, txtContact.getText().trim());
            ps.setInt(6, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient updated successfully.");
            clearFields();
            loadPatients("");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deletePatient() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this patient record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM patients WHERE patient_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient deleted successfully.");
            clearFields();
            loadPatients("");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void loadPatients(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT patient_id, full_name, age, gender, address, contact " +
                     "FROM patients WHERE full_name LIKE ? ORDER BY patient_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("patient_id"), rs.getString("full_name"),
                        rs.getInt("age"), rs.getString("gender"),
                        rs.getString("address"), rs.getString("contact")
                    });
                }
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private boolean validateFields() {
        if (txtName.getText().trim().isEmpty() || txtAge.getText().trim().isEmpty()
                || txtGender.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name, Age, and Gender are required.");
            return false;
        }
        try {
            int age = Integer.parseInt(txtAge.getText().trim());
            if (age < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid non-negative number.");
            return false;
        }
        return true;
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtGender.setText("");
        txtAddress.setText("");
        txtContact.setText("");
        table.clearSelection();
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientsForm().setVisible(true));
    }
}
