package ui;

import javax.swing.*;
import dao.PassengerDAO;
import model.Passenger;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Panel to enter passenger details for a booking.
 * Supports multi-passenger entry with seat numbers.
 */
public class PassengerDetailsPanel extends JDialog {

    private int bookingId;
    private int busId;
    private int seatNumber; // Added to show which passenger

    private JTextField txtName;
    private JComboBox<String> cmbGender;
    private JTextField txtAge;
    private JTextField txtPhone;

    public PassengerDetailsPanel(int bookingId, int busId, int seatNumber) {
        super((Frame) null, "Enter Passenger Details - Seat " + seatNumber, true);
        this.bookingId = bookingId;
        this.busId = busId;
        this.seatNumber = seatNumber;

        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents();
    }

    private void initComponents() {
        JLabel lblSeat = new JLabel("Passenger " + seatNumber);
        lblSeat.setBounds(30, 10, 200, 20);
        lblSeat.setFont(new Font("Arial", Font.BOLD, 14));
        add(lblSeat);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(30, 40, 100, 25);
        add(lblName);

        txtName = new JTextField();
        txtName.setBounds(150, 40, 200, 25);
        add(txtName);

        JLabel lblGender = new JLabel("Gender:");
        lblGender.setBounds(30, 80, 100, 25);
        add(lblGender);

        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cmbGender.setBounds(150, 80, 200, 25);
        add(cmbGender);

        JLabel lblAge = new JLabel("Age:");
        lblAge.setBounds(30, 120, 100, 25);
        add(lblAge);

        txtAge = new JTextField();
        txtAge.setBounds(150, 120, 200, 25);
        add(txtAge);

        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setBounds(30, 160, 100, 25);
        add(lblPhone);

        txtPhone = new JTextField();
        txtPhone.setBounds(150, 160, 200, 25);
        add(txtPhone);

        JButton btnSave = new JButton("Save");
        btnSave.setBounds(150, 210, 100, 30);
        add(btnSave);

        btnSave.addActionListener(e -> savePassenger());
    }

    private void savePassenger() {
        String name = txtName.getText().trim();
        String gender = (String) cmbGender.getSelectedItem();
        String ageStr = txtAge.getText().trim();
        String phone = txtPhone.getText().trim();

        if (name.isEmpty() || ageStr.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid age!");
            return;
        }

        Passenger p = new Passenger();
        p.setBookingId(bookingId);
        p.setBusId(busId);
        p.setName(name);
        p.setGender(gender);
        p.setAge(age);
        p.setPhone(phone);

        boolean success = PassengerDAO.addPassenger(p);
        if (success) {
            JOptionPane.showMessageDialog(this, "Passenger " + seatNumber + " details saved successfully!");
            dispose(); // close the window
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save passenger details!");
        }
    }

    // Optional: allow parent to listen for window closing
    public void addCloseListener(WindowAdapter adapter) {
        this.addWindowListener(adapter);
    }
}
