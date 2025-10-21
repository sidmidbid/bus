package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.BookingDAO;
import dao.BusStopDAO;
import model.Booking;
import model.BusStop;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class MyBookingsPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private final int loggedInUserId;

    public MyBookingsPanel(int userId) {
        this.loggedInUserId = userId;

        setTitle("My Bookings");
        setSize(1100, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // ✅ Added "Seat Numbers" column to show contiguous seats
        String[] columns = {
                "Booking ID", "Bus ID", "Origin", "Destination",
                "Departure Time", "Arrival Time", "Journey Date",
                "Seats", "Seat Numbers", "Total Fare"
        };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 1050, 250);
        add(scroll);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(440, 300, 200, 35);
        add(btnRefresh);

        loadBookings();

        btnRefresh.addActionListener(e -> loadBookings());

        setVisible(true);
    }

    private void loadBookings() {
        model.setRowCount(0);
        List<Booking> bookings = BookingDAO.getUserBookings(loggedInUserId);

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Booking b : bookings) {
            // Get departure & arrival times from BusStopDAO
            BusStop originStop = BusStopDAO.getStopByName(b.getBusId(), b.getOrigin());
            BusStop destStop = BusStopDAO.getStopByName(b.getBusId(), b.getDestination());

            String depTime = (originStop != null && originStop.getArrivalTime() != null)
                    ? originStop.getArrivalTime()
                    : "N/A";

            String arrTime = (destStop != null && destStop.getArrivalTime() != null)
                    ? destStop.getArrivalTime()
                    : "N/A";

            // ✅ Display contiguous seat numbers if present; fallback to single seatNumber
            String seatNums = (b.getSeatNumbers() != null && !b.getSeatNumbers().isEmpty())
                    ? b.getSeatNumbers()
                    : String.valueOf(b.getSeatNumber());

            model.addRow(new Object[]{
                    b.getBookingId(),
                    b.getBusId(),
                    b.getOrigin(),
                    b.getDestination(),
                    depTime,
                    arrTime,
                    b.getJourneyDate(),
                    b.getSeats(),
                    seatNums,
                    b.getTotalFare()
            });
        }
    }
}
