package ui;

import dao.BookingDAO;
import dao.PassengerDAO;
import dao.BusStopDAO;
import model.Bus;
import model.BusStop;
import model.Passenger;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A window for booking tickets and collecting passenger details.
 */
public class UserBookingPanel extends JFrame {

    private final int userId;
    private final Bus bus;

    public UserBookingPanel(int userId, Bus bus) {
        this.userId = userId;
        this.bus = bus;

        setTitle("Book Seats - " + bus.getBusName());
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildBookingUI();

        setVisible(true);
    }

    private void buildBookingUI() {
        // Fetch stops for this bus
        List<BusStop> stops = BusStopDAO.getStopsByBus(bus.getBusId());
        if (stops == null || stops.size() < 2) {
            JOptionPane.showMessageDialog(this, "Bus does not have enough stops.");
            dispose();
            return;
        }

        List<String> stopNames = stops.stream()
                .map(BusStop::getStopName)
                .collect(Collectors.toList());

        JComboBox<String> cmbOrigin = new JComboBox<>(stopNames.toArray(new String[0]));
        JComboBox<String> cmbDestination = new JComboBox<>(stopNames.toArray(new String[0]));
        JTextField txtSeats = new JTextField();
        JTextField txtDate = new JTextField(LocalDate.now().toString());

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Origin:"));
        panel.add(cmbOrigin);
        panel.add(new JLabel("Destination:"));
        panel.add(cmbDestination);
        panel.add(new JLabel("Number of Seats:"));
        panel.add(txtSeats);
        panel.add(new JLabel("Journey Date (YYYY-MM-DD):"));
        panel.add(txtDate);

        int option = JOptionPane.showConfirmDialog(
                this, panel, "Booking Details", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            dispose();
            return;
        }

        // Validate origin & destination
        String origin = (String) cmbOrigin.getSelectedItem();
        String destination = (String) cmbDestination.getSelectedItem();
        if (origin == null || destination == null) {
            JOptionPane.showMessageDialog(this, "Invalid origin or destination!");
            dispose();
            return;
        }

        int originIndex = stopNames.indexOf(origin);
        int destIndex = stopNames.indexOf(destination);
        if (destIndex <= originIndex) {
            JOptionPane.showMessageDialog(this, "Destination must be after origin!");
            dispose();
            return;
        }

        // Distance calculation
        int distance = stops.get(destIndex).getDistanceFromStart()
                - stops.get(originIndex).getDistanceFromStart();

        // Fare calculation by bus type
        double farePerKm;
        switch (bus.getBusType().toLowerCase()) {
            case "ac":      farePerKm = 2.5; break;
            case "sleeper": farePerKm = 2.0; break;
            case "volvo":   farePerKm = 3.0; break;
            default:        farePerKm = 1.5; break;
        }

        int seats;
        try {
            seats = Integer.parseInt(txtSeats.getText().trim());
            if (seats <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid seat number!");
            dispose();
            return;
        }

        double farePerSeat = farePerKm * distance;
        double totalFare = Math.round(farePerSeat * seats * 100.0) / 100.0;

        // Journey date validation
        LocalDate journeyDate;
        try {
            journeyDate = LocalDate.parse(txtDate.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format!");
            dispose();
            return;
        }

        // Booking confirmation
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bus: " + bus.getBusName() +
                        "\nFrom: " + origin + " → " + destination +
                        "\nSeats: " + seats +
                        "\nDistance: " + distance + " km" +
                        "\nTotal Fare: ₹" + totalFare,
                "Confirm Booking", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            dispose();
            return;
        }

        // Save main booking & retrieve generated bookingId
        int bookingId = BookingDAO.bookSeats(
                userId,
                bus.getBusId(),
                0,                 // seatNumber placeholder
                journeyDate,
                seats,
                origin,
                destination,
                distance,
                totalFare
        );

        if (bookingId <= 0) {
            JOptionPane.showMessageDialog(this, "Booking failed!");
            dispose();
            return;
        }

        // Collect passenger details one by one
        for (int i = 1; i <= seats; i++) {
            JTextField nameField = new JTextField();
            JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
            JTextField ageField = new JTextField();
            JTextField phoneField = new JTextField();

            Object[] msg = {
                    "Passenger " + i + " Name:", nameField,
                    "Gender:", genderBox,
                    "Age:", ageField,
                    "Phone Number:", phoneField
            };

            int passOpt = JOptionPane.showConfirmDialog(
                    this, msg, "Passenger " + i, JOptionPane.OK_CANCEL_OPTION);
            if (passOpt != JOptionPane.OK_OPTION) break;

            Passenger p = new Passenger();
            p.setBookingId(bookingId);    // link passenger to this booking
            p.setBusId(bus.getBusId());
            p.setName(nameField.getText().trim());
            p.setGender((String) genderBox.getSelectedItem());
            try {
                p.setAge(Integer.parseInt(ageField.getText().trim()));
            } catch (NumberFormatException ex) {
                p.setAge(0);
            }
            p.setPhone(phoneField.getText().trim());

            PassengerDAO.addPassenger(p);
        }

        JOptionPane.showMessageDialog(this,
                "✅ Booking Successful!\nTotal Fare: ₹" + totalFare);
        dispose();
    }
}
