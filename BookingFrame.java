package ui;

import javax.swing.*;
import dao.BookingDAO;
import model.Bus;
import java.time.LocalDate;

public class BookingFrame extends JFrame {

    private int userId;
    private Bus bus;
    private String origin;
    private String destination;
    private String date;

    public BookingFrame(int userId, Bus bus, String origin, String destination, String date) {
        this.userId = userId;
        this.bus = bus;
        this.origin = origin;
        this.destination = destination;
        this.date = date;

        setTitle("Confirm Booking - " + bus.getBusName());
        setSize(400, 350);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblBus = new JLabel("Bus: " + bus.getBusName() + " (" + bus.getBusType() + ")");
        lblBus.setBounds(20, 20, 350, 25);
        add(lblBus);

        JLabel lblRoute = new JLabel("Route: " + origin + " → " + destination);
        lblRoute.setBounds(20, 50, 350, 25);
        add(lblRoute);

        JLabel lblDate = new JLabel("Date: " + date);
        lblDate.setBounds(20, 80, 200, 25);
        add(lblDate);

        JLabel lblSeats = new JLabel("Number of Seats:");
        lblSeats.setBounds(20, 120, 120, 25);
        add(lblSeats);

        JTextField txtSeats = new JTextField();
        txtSeats.setBounds(150, 120, 100, 25);
        add(txtSeats);

        JLabel lblFare = new JLabel("Fare per KM: ₹" + bus.getFare());
        lblFare.setBounds(20, 160, 200, 25);
        add(lblFare);

        JButton btnConfirm = new JButton("Confirm Booking");
        btnConfirm.setBounds(120, 220, 160, 35);
        add(btnConfirm);

        btnConfirm.addActionListener(e -> {
            int seats;
            try {
                seats = Integer.parseInt(txtSeats.getText());
                if (seats <= 0) throw new NumberFormatException();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid number of seats!");
                return;
            }

            // Calculate distance and fare
            int distance = bus.getDistanceKm();
            double totalFare = distance * bus.getFare() * seats;

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm Booking:\nBus: " + bus.getBusName() +
                "\nFrom: " + origin +
                "\nTo: " + destination +
                "\nDate: " + date +
                "\nSeats: " + seats +
                "\nTotal Fare: ₹" + totalFare,
                "Confirm Booking",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = BookingDAO.bookSeats(
                    userId,
                    bus.getBusId(),
                    1, // default seat number (can be improved later)
                    LocalDate.parse(date),
                    seats,
                    origin,
                    destination,
                    distance,
                    totalFare
                )>0;

                if (success) {
                    JOptionPane.showMessageDialog(this, "✅ Booking Successful!");
                    dispose();

                    // 👉 Next: allow food order
                    new FoodOrderPanel(userId, bus.getBusId(), destination, 1, "00:00"); // bookingId can be fetched later
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Booking Failed!");
                }
            }
        });

        setVisible(true);
    }
}
