package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.BookingDAO;
import model.Booking;
import java.util.List;

public class CancelBookingPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int loggedInUserId;

    public CancelBookingPanel(int userId) {
        this.loggedInUserId = userId;

        setTitle("Cancel Booking");
        setSize(900, 400);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {"Booking ID", "Bus ID", "Seat No.", "Journey Date", "Seats", "Origin", "Destination", "Fare"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 850, 200);
        add(scroll);

        JButton btnCancel = new JButton("Cancel Selected Booking");
        btnCancel.setBounds(300, 250, 250, 30);
        add(btnCancel);

        loadBookings();

        // cancel booking
        btnCancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a booking first!");
                return;
            }

            int bookingId = (int) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(null,
                    "Are you sure you want to cancel booking #" + bookingId + "?",
                    "Cancel Booking", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                BookingDAO.cancelBooking(bookingId);
                loadBookings();
                JOptionPane.showMessageDialog(null, "Booking Cancelled!");
            }
        });

        setVisible(true);
    }

    private void loadBookings() {
        model.setRowCount(0);
        List<Booking> bookings = BookingDAO.getUserBookings(loggedInUserId);
        for (Booking b : bookings) {
            model.addRow(new Object[]{
                b.getBookingId(),
                b.getBusId(),
                b.getSeatNumber(),
                b.getJourneyDate(),
                b.getSeats(),
                b.getOrigin(),
                b.getDestination(),
                b.getTotalFare()
            });
        }
    }
}
