package ui;

import javax.swing.*;
import dao.PassengerDAO;
import model.Passenger;

public class PassengerDetailsFrame extends JFrame {

    public PassengerDetailsFrame(int bookingId, int busId) {
        setTitle("Enter Passenger Details");
        setSize(400, 400);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(30, 30, 100, 25);
        add(lblName);

        JTextField tfName = new JTextField();
        tfName.setBounds(150, 30, 200, 25);
        add(tfName);

        JLabel lblGender = new JLabel("Gender:");
        lblGender.setBounds(30, 70, 100, 25);
        add(lblGender);

        JComboBox<String> cbGender = new JComboBox<>(new String[]{"Male","Female","Other"});
        cbGender.setBounds(150, 70, 200, 25);
        add(cbGender);

        JLabel lblAge = new JLabel("Age:");
        lblAge.setBounds(30, 110, 100, 25);
        add(lblAge);

        JTextField tfAge = new JTextField();
        tfAge.setBounds(150, 110, 200, 25);
        add(tfAge);

        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setBounds(30, 150, 100, 25);
        add(lblPhone);

        JTextField tfPhone = new JTextField();
        tfPhone.setBounds(150, 150, 200, 25);
        add(tfPhone);

        JButton btnSave = new JButton("Save");
        btnSave.setBounds(150, 200, 100, 30);
        add(btnSave);

        btnSave.addActionListener(e -> {
            try {
                Passenger p = new Passenger();
                p.setBookingId(bookingId);
                p.setBusId(busId);
                p.setName(tfName.getText());
                p.setGender(cbGender.getSelectedItem().toString());
                p.setAge(Integer.parseInt(tfAge.getText()));
                p.setPhone(tfPhone.getText());

                boolean success = PassengerDAO.addPassenger(p);
                JOptionPane.showMessageDialog(this,
                        success ? "Passenger Saved ✅" : "Failed ❌");
                if (success) dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
            }
        });

        setVisible(true);
    }
}
