package forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import database.DBConnection;

public class DoctorsForm extends JFrame {
    private JTextField txtId, txtName, txtSpecialization, txtContact, txtSearch;
    private JTable table;
    private DefaultTableModel model;

    public DoctorsForm() {
        setTitle("Clinic Management System - Doctors");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("DOCTOR MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        txtId = new JTextField();
        txtId.setEditable(false);
        txtName = new JTextField();
        txtSpecialization = new JTextField();
        txtContact = new JTextField();

        form.add(new JLabel("Doctor ID (auto-generated):"));
        form.add(txtId);
        form.add(new JLabel("Full Name:"));
        form.add(txtName);
        form.add(new JLabel("Specialization:"));
        form.add(txtSpecialization);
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

        txtSearch = new JTextField(25);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by name:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        model = new DefaultTableModel(new String[]{"ID", "Full Name", "Specialization", "Contact"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel tableArea = new JPanel(new BorderLayout(8, 8));
        tableArea.add(searchPanel, BorderLayout.NORTH);
        tableArea.add(new JScrollPane(table), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, tableArea);
        split.setResizeWeight(0.4);
        main.add(split, BorderLayout.CENTER);
        setContentPane(main);

        btnAdd.addActionListener(e -> addDoctor());
        btnUpdate.addActionListener(e -> updateDoctor());
        btnDelete.addActionListener(e -> deleteDoctor());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> loadDoctors(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadDoctors("");
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtSpecialization.setText(model.getValueAt(row, 2).toString());
                txtContact.setText(model.getValueAt(row, 3).toString());
            }
        });

        loadDoctors("");
    }

    private void addDoctor() {
        if (!validateFields()) return;
        String sql = "INSERT INTO doctors (full_name, specialization, contact) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtSpecialization.getText().trim());
            ps.setString(3, txtContact.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Doctor added successfully.");
            clearFields();
            loadDoctors("");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void updateDoctor() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a doctor from the table first.");
            return;
        }
        if (!validateFields()) return;
        String sql = "UPDATE doctors SET full_name=?, specialization=?, contact=? WHERE doctor_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtSpecialization.getText().trim());
            ps.setString(3, txtContact.getText().trim());
            ps.setInt(4, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Doctor updated successfully.");
            clearFields();
            loadDoctors("");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteDoctor() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a doctor from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this doctor record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM doctors WHERE doctor_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Doctor deleted successfully.");
            clearFields();
            loadDoctors("");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void loadDoctors(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT doctor_id, full_name, specialization, contact " +
                     "FROM doctors WHERE full_name LIKE ? ORDER BY doctor_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("doctor_id"), rs.getString("full_name"),
                        rs.getString("specialization"), rs.getString("contact")
                    });
                }
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private boolean validateFields() {
        if (txtName.getText().trim().isEmpty() || txtSpecialization.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name and Specialization are required.");
            return false;
        }
        return true;
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtSpecialization.setText("");
        txtContact.setText("");
        table.clearSelection();
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DoctorsForm().setVisible(true));
    }
}
