package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.BusDAO;
import dao.BookingDAO;
import dao.BusStopDAO;
import model.Bus;
import model.BusStop;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class UserPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int loggedInUserId;

    public UserPanel(int userId) {
        this.loggedInUserId = userId;

        setTitle("Bus Booking - User");
        setSize(950, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ---------- Table ----------
        String[] columns = {
                "Bus ID", "Name", "Type", "Seats", "Route",
                "Fare/km", "Origin", "Destination",
                "Departure", "Arrival", "Total Distance (km)"
        };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 890, 200);
        add(scroll);

        // ---------- Buttons ----------
        JButton btnBookSeats = new JButton("Book Seats");
        btnBookSeats.setBounds(50, 250, 150, 30);
        add(btnBookSeats);

        JButton btnOrderFood = new JButton("Order Food");
        btnOrderFood.setBounds(250, 250, 150, 30);
        add(btnOrderFood);

        JButton btnMyBookings = new JButton("My Bookings");
        btnMyBookings.setBounds(450, 250, 150, 30);
        add(btnMyBookings);

        loadBuses();

        btnBookSeats.addActionListener(e -> handleSeatBooking());
        btnOrderFood.addActionListener(e -> handleFoodOrder());
        btnMyBookings.addActionListener(e -> new MyBookingsPanel(loggedInUserId));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    /** Load all buses into the table */
    private void loadBuses() {
        model.setRowCount(0);
        List<Bus> buses = BusDAO.getAllBuses();
        for (Bus b : buses) {
            model.addRow(new Object[]{
                    b.getBusId(),
                    b.getBusName(),
                    b.getBusType(),
                    b.getSeats(),
                    b.getRoute(),
                    b.getFarePerKm(),
                    b.getOrigin(),
                    b.getDestination(),
                    b.getDepartureTime(),
                    b.getArrivalTime(),
                    b.getTotalDistance()
            });
        }
    }

    /** Fetch the Bus object for the selected row */
    private Bus getSelectedBus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a bus first!");
            return null;
        }
        int busId = (int) model.getValueAt(row, 0);
        for (Bus b : BusDAO.getAllBuses()) {
            if (b.getBusId() == busId) return b;
        }
        return null;
    }

    /** Seat-booking flow */
    private void handleSeatBooking() {
        Bus bus = getSelectedBus();
        if (bus == null) return;

        List<BusStop> stops = BusStopDAO.getStopsByBus(bus.getBusId());
        if (stops == null || stops.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No stops defined for this bus!");
            return;
        }

        List<String> stopNames = stops.stream()
                .map(BusStop::getStopName)
                .collect(Collectors.toList());

        String origin = (String) JOptionPane.showInputDialog(
                this, "Select origin:", "Origin",
                JOptionPane.QUESTION_MESSAGE, null,
                stopNames.toArray(), stopNames.get(0));
        if (origin == null) return;

        String destination = (String) JOptionPane.showInputDialog(
                this, "Select destination:", "Destination",
                JOptionPane.QUESTION_MESSAGE, null,
                stopNames.toArray(), stopNames.get(stopNames.size() - 1));
        if (destination == null) return;

        int originIndex = stopNames.indexOf(origin);
        int destIndex = stopNames.indexOf(destination);
        if (destIndex <= originIndex) {
            JOptionPane.showMessageDialog(this, "Destination must be after origin!");
            return;
        }

        int distance = stops.get(destIndex).getDistanceFromStart()
                     - stops.get(originIndex).getDistanceFromStart();

        double farePerKm;
        switch (bus.getBusType().toLowerCase()) {
            case "ac":      farePerKm = 2.5; break;
            case "sleeper": farePerKm = 2.0; break;
            case "volvo":   farePerKm = 3.0; break;
            default:        farePerKm = 1.5; break;
        }
        double farePerSeat = farePerKm * distance;

        int seats;
        try {
            seats = Integer.parseInt(JOptionPane.showInputDialog(
                    this,
                    "Booking from " + origin + " to " + destination +
                    "\nDistance: " + distance + " km" +
                    "\nFare per seat: ₹" + String.format("%.2f", farePerSeat) +
                    "\nEnter number of seats:"
            ));
            if (seats <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid seat number!");
            return;
        }

        double totalFare = Math.round(farePerSeat * seats * 100.0) / 100.0;

        LocalDate journeyDate;
        try {
            String dateInput = JOptionPane.showInputDialog(
                    this, "Enter journey date (YYYY-MM-DD):",
                    LocalDate.now().toString());
            journeyDate = LocalDate.parse(dateInput);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format!");
            return;
        }

     // After confirming booking:
        int bookingId = BookingDAO.bookSeats(
                loggedInUserId,
                bus.getBusId(),
                1,        // seatNumber placeholder
                journeyDate,
                seats,
                origin,
                destination,
                distance,
                totalFare
        );

        System.out.println("Generated bookingId: " + bookingId); // Debug: ensure >0

        if (bookingId > 0) {
            JOptionPane.showMessageDialog(this, "✅ Booking Successful!\nTotal Fare: ₹" + totalFare);

            // Open Passenger Details popup
            new PassengerDetailsPanel(bookingId, bus.getBusId(), seats);

        } else {
            JOptionPane.showMessageDialog(this, "❌ Booking Failed!");
        }

    }

    /** Food-order flow */
    private void handleFoodOrder() {
        Bus bus = getSelectedBus();
        if (bus == null) return;

        List<BusStop> stops = BusStopDAO.getStopsByBus(bus.getBusId());
        if (stops == null || stops.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bus does not have stops defined!");
            return;
        }

        List<String> stopNames = stops.stream()
                .map(BusStop::getStopName)
                .collect(Collectors.toList());

        String deliveryStop = (String) JOptionPane.showInputDialog(
                this,
                "Select bus stop for food delivery:",
                "Delivery Stop",
                JOptionPane.QUESTION_MESSAGE,
                null,
                stopNames.toArray(),
                stopNames.get(0)
        );
        if (deliveryStop == null) return;

        new FoodOrderPanel(loggedInUserId, bus.getBusId(), deliveryStop, -1,"00:00");
    }
}
