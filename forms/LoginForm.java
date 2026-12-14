
package forms;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginForm() {
        setTitle("Clinic Management System - Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel("CLINIC MANAGEMENT SYSTEM");
        lblTitle.setBounds(55, 30, 350, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(lblTitle);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(60, 100, 100, 25);
        panel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(160, 100, 220, 30);
        panel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(60, 150, 100, 25);
        panel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(160, 150, 220, 30);
        panel.add(txtPassword);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(160, 210, 220, 35);
        panel.add(btnLogin);

        // LOGIN BUTTON ACTION
        btnLogin.addActionListener(e -> {

            String username = txtUsername.getText();
            String password = new String(txtPassword.getPassword());

            if (username.equals("admin") && password.equals("1234")) {

                JOptionPane.showMessageDialog(
                    this, "Login Successful!"
                );

                dispose();
                new Dashboard().setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                    this, "Invalid Username or Password!"
                );

            }
        });

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
