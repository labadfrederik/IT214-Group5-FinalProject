package forms;

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/*
 * Shared CRUD screen. Concrete forms inherit this class and supply
 * their own table/column configuration.
 */
public abstract class CrudForm extends JFrame {
    private final String table;
    private final String idColumn;
    private final String[] columns;
    private final String[] labels;
    private final JTable grid;
    private final DefaultTableModel model;

    protected CrudForm(String title, String table, String idColumn,
                       String[] columns, String[] labels) {
        this.table = table;
        this.idColumn = idColumn;
        this.columns = columns;
        this.labels = labels;

        setTitle(title);
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] headers = new String[columns.length + 1];
        headers[0] = idColumn;
        System.arraycopy(columns, 0, headers, 1, columns.length);
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        grid = new JTable(model);

        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit Selected");
        JButton delete = new JButton("Delete Selected");
        JButton refresh = new JButton("Refresh");
        JPanel buttons = new JPanel();
        buttons.add(add); buttons.add(edit); buttons.add(delete); buttons.add(refresh);

        add.addActionListener(e -> addRecord());
        edit.addActionListener(e -> editRecord());
        delete.addActionListener(e -> deleteRecord());
        refresh.addActionListener(e -> loadRecords());

        add(new JScrollPane(grid), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        loadRecords();
    }

    private void loadRecords() {
        model.setRowCount(0);
        String sql = "SELECT " + idColumn + ", " + String.join(", ", columns)
                   + " FROM " + table + " ORDER BY " + idColumn + " DESC";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Object[] row = new Object[columns.length + 1];
                row[0] = rs.getObject(1);
                for (int i = 0; i < columns.length; i++) row[i + 1] = rs.getObject(i + 2);
                model.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Unable to load records: " + ex.getMessage());
        }
    }

    private String[] collectValues(String title, Object[] existing) {
        JTextField[] fields = new JTextField[labels.length];
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 6, 6));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i] + ":"));
            fields[i] = new JTextField(existing == null || existing[i] == null
                    ? "" : existing[i].toString());
            panel.add(fields[i]);
        }
        int result = JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return null;

        String[] values = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            values[i] = fields[i].getText().trim();
            if (values[i].isEmpty()) {
                JOptionPane.showMessageDialog(this, labels[i] + " is required.");
                return null;
            }
        }
        return values;
    }

    private void addRecord() {
        String[] values = collectValues("Add " + table, null);
        if (values == null) return;
        String marks = String.join(",", java.util.Collections.nCopies(columns.length, "?"));
        String sql = "INSERT INTO " + table + " (" + String.join(",", columns)
                   + ") VALUES (" + marks + ")";
        executeUpdate(sql, values, null, "Record added successfully.");
    }

    private void editRecord() {
        int row = grid.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a record first.");
            return;
        }
        Object[] old = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) old[i] = model.getValueAt(row, i + 1);
        String[] values = collectValues("Edit " + table, old);
        if (values == null) return;

        StringBuilder set = new StringBuilder();
        for (String col : columns) {
            if (set.length() > 0) set.append(", ");
            set.append(col).append("=?");
        }
        String sql = "UPDATE " + table + " SET " + set + " WHERE " + idColumn + "=?";
        executeUpdate(sql, values, model.getValueAt(row, 0), "Record updated successfully.");
    }

    private void deleteRecord() {
        int row = grid.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a record first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected record?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM " + table + " WHERE " + idColumn + "=?";
        executeUpdate(sql, new String[0], model.getValueAt(row, 0), "Record deleted successfully.");
    }

    private void executeUpdate(String sql, String[] values, Object id, String success) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int index = 1;
            for (String value : values) ps.setString(index++, value);
            if (id != null) ps.setObject(index, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, success);
            loadRecords();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database operation failed: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
