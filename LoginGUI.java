package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import dao.UserDAO;
import dao.AdminDAO;
import java.awt.*;

/**
 * Modern, visually appealing login interface for the bus booking system
 */
public class LoginGUI extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JPanel mainPanel;

    public LoginGUI() {
        setTitle("Bus Booking System - Login");
        setSize(450, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(40, 50, 40, 50));

        // Header Section
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Login Form
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(245, 247, 250));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Icon/Logo placeholder
        JLabel iconLabel = new JLabel("🚌");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(iconLabel);

        header.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel titleLabel = new JLabel("Bus Booking System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(titleLabel);

        header.add(Box.createRigidArea(new Dimension(0, 8)));

        JLabel subtitleLabel = new JLabel("Sign in to continue");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(subtitleLabel);

        return header;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(30, 30, 30, 30)
        ));

        // Role Selection
        JLabel lblRole = new JLabel("Login as");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRole.setForeground(new Color(71, 85, 105));
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(lblRole);

        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        cmbRole = new JComboBox<>(new String[]{"User", "Admin"});
        cmbRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cmbRole.setBackground(Color.WHITE);
        formPanel.add(cmbRole);

        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Username Field
        JLabel lblUsername = new JLabel("Email / Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsername.setForeground(new Color(71, 85, 105));
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(lblUsername);

        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        formPanel.add(txtUsername);

        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Password Field
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassword.setForeground(new Color(71, 85, 105));
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(lblPassword);

        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        formPanel.add(txtPassword);

        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Login Button
        JButton btnLogin = new JButton("Sign In");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(new Color(37, 99, 235));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> handleLogin());

        // Hover effect
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(29, 78, 216));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(37, 99, 235));
            }
        });

        formPanel.add(btnLogin);

        return formPanel;
    }

    private void handleLogin() {
        String role = (String) cmbRole.getSelectedItem();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showModernDialog("Please enter both username/email and password!", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if ("Admin".equalsIgnoreCase(role)) {
            boolean ok = AdminDAO.login(username, password);
            if (ok) {
                showModernDialog("Welcome back, Admin!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new AdminPanel();
            } else {
                showModernDialog("Invalid admin credentials!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            int userId = UserDAO.login(username, password);
            if (userId > 0) {
                showModernDialog("Welcome back!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new BusSearchPanel(userId);
            } else {
                showModernDialog("Invalid email or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showModernDialog(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginGUI::new);
    }
}