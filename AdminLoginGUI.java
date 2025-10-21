package ui;

import dao.AdminDAO;

import javax.swing.*;

public class AdminLoginGUI extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public AdminLoginGUI() {
        setTitle("Admin Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        JLabel lblTitle = new JLabel("Admin Login");
        lblTitle.setBounds(150, 20, 100, 25);
        add(lblTitle);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(50, 70, 100, 25);
        add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(150, 70, 150, 25);
        add(txtUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(50, 110, 100, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 110, 150, 25);
        add(txtPassword);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(150, 160, 100, 30);
        add(btnLogin);

        btnLogin.addActionListener(e -> {
            String username = txtUsername.getText();
            String password = new String(txtPassword.getPassword());

            boolean valid = AdminDAO.validateAdmin(username, password);

            if (valid) {
                JOptionPane.showMessageDialog(null, "Login successful!");
                dispose();
                new AdminPanel(); // open admin dashboard
            } else {
                JOptionPane.showMessageDialog(null, "Invalid username or password.");
            }
        });
    }

    public static void main(String[] args) {
        new AdminLoginGUI();
    }
}
