package forms;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import database.DBConnection;

public class Dashboard extends JFrame {

    private JLabel lblPatients;
    private JLabel lblDoctors;
    private JLabel lblAppointments;
    private JLabel lblConsultations;

    public Dashboard() {

        setTitle("Clinic Management System - Dashboard");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 600));
        sidebar.setBackground(new Color(25, 55, 90));
        sidebar.setLayout(new GridLayout(8, 1, 5, 5));

        JLabel title = new JLabel(" CLINIC SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        sidebar.add(title);

        String[] menus = {
            "Dashboard",
            "Patients",
            "Doctors",
            "Appointment",
            "Consultation",
            "Reports",
            "Logout"
        };

        for (String menu : menus) {

            JButton btn = new JButton(menu);
            btn.setFocusPainted(false);

            sidebar.add(btn);

            if (menu.equals("Patients")) {
        btn.addActionListener(e -> {
            new PatientsForm().setVisible(true);
        });
    }

               if (menu.equals("Doctors")) {
        btn.addActionListener(e -> {
            new DoctorsForm().setVisible(true);
        });
    }

              if (menu.equals("Appointment")) {
        btn.addActionListener(e -> {
            new AppointmentForm().setVisible(true);
        });
    }

             if (menu.equals("Consultation")) {
        btn.addActionListener(e -> {
            new ConsultationForm().setVisible(true);
        });
    }

             if (menu.equals("Reports")) {
        btn.addActionListener(e -> {
            new ReportsForm().setVisible(true);
        });
    }


            if (menu.equals("Logout")) {
                btn.addActionListener(e -> {
                    dispose();
                    new LoginForm().setVisible(true);
                });
            }
        }

        // MAIN CONTENT
        JPanel content = new JPanel();
        content.setBackground(new Color(240, 245, 250));
        content.setLayout(new BorderLayout());

        JLabel heading = new JLabel("  Dashboard Overview");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setPreferredSize(new Dimension(700, 80));

        content.add(heading, BorderLayout.NORTH);

        // CARDS
        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setBackground(new Color(240, 245, 250));
        cards.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        lblPatients = new JLabel("0");
        lblDoctors = new JLabel("0");
        lblAppointments = new JLabel("0");
        lblConsultations = new JLabel("0");

        cards.add(createCard("Total Patients", lblPatients));
        cards.add(createCard("Total Doctors", lblDoctors));
        cards.add(createCard("Total Appointments", lblAppointments));
        cards.add(createCard("Completed Consultations", lblConsultations));

        content.add(cards, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        loadDashboardCounts();
    }

    private JPanel createCard(String title, JLabel value) {

        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JLabel lblTitle = new JLabel(title, JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));

        value.setHorizontalAlignment(JLabel.CENTER);
        value.setFont(new Font("Arial", Font.BOLD, 30));
        value.setForeground(new Color(30, 100, 180));

        card.add(lblTitle);
        card.add(value);

        return card;
    }

    private void loadDashboardCounts() {

        try (Connection conn = DBConnection.getConnection()) {

            String[] queries = {
                "SELECT COUNT(*) FROM patients",
                "SELECT COUNT(*) FROM doctors",
                "SELECT COUNT(*) FROM appointments",
                "SELECT COUNT(*) FROM consultations WHERE status = 'Completed'"
            };

            JLabel[] labels = {
                lblPatients,
                lblDoctors,
                lblAppointments,
                lblConsultations
            };

            for (int i = 0; i < queries.length; i++) {

                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(queries[i])) {

                    if (rs.next()) {
                        labels[i].setText(rs.getString(1));
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "Dashboard error: " + e.getMessage()
            );
        }
    }
}