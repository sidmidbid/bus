package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.BusDAO;
import dao.BusStopDAO;
import model.Bus;
import model.BusStop;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class BusResultsFrame extends JFrame {

    private int userId;
    private String origin, destination, dateStr;
    private JTable table;
    private DefaultTableModel model;

    public BusResultsFrame(int userId, String origin, String destination, String dateStr) {
        this.userId = userId;
        this.origin = origin;
        this.destination = destination;
        this.dateStr = dateStr;

        setTitle("Available Buses");
        setSize(1000, 500);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadBuses();
        setVisible(true);
    }

    private void initComponents() {
        String[] columns = {"Bus ID", "Name", "Type", "Seats", "Origin", "Destination", "Departure", "Arrival", "Distance (km)", "Fare"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 30, 920, 350);
        add(scroll);

        JButton btnBook = new JButton("Book Selected Bus");
        btnBook.setBounds(30, 400, 180, 30);
        add(btnBook);

        JButton btnOrderFood = new JButton("Order Food");
        btnOrderFood.setBounds(230, 400, 180, 30);
        add(btnOrderFood);

        btnBook.addActionListener(e -> bookSelectedBus());
        btnOrderFood.addActionListener(e -> orderFood());
    }

    private void loadBuses() {
        model.setRowCount(0);
        List<Bus> buses = BusDAO.getAllBuses();

        for (Bus bus : buses) {
            List<BusStop> busStops = BusStopDAO.getStopsByBus(bus.getBusId());
            if (busStops == null || busStops.isEmpty()) continue;

            List<String> stopNames = busStops.stream().map(BusStop::getStopName).collect(Collectors.toList());
            if (stopNames.contains(origin) && stopNames.contains(destination)) {
                int originIndex = stopNames.indexOf(origin);
                int destIndex = stopNames.indexOf(destination);
                if (destIndex > originIndex) {
                    int distance = busStops.get(destIndex).getDistanceFromStart() - busStops.get(originIndex).getDistanceFromStart();
                    double farePerKm = switch (bus.getBusType().toLowerCase()) {
                        case "ac" -> 2.5;
                        case "sleeper" -> 2.0;
                        case "volvo" -> 3.0;
                        default -> 1.5;
                    };
                    double fare = distance * farePerKm;

                    model.addRow(new Object[]{
                            bus.getBusId(),
                            bus.getBusName(),
                            bus.getBusType(),
                            bus.getSeats(),
                            origin,
                            destination,
                            bus.getDepartureTime(),
                            bus.getArrivalTime(),
                            distance,
                            fare
                    });
                }
            }
        }
    }

    private void bookSelectedBus() {
        JOptionPane.showMessageDialog(this, "Booking logic goes here!");
        // (You already had BookingDAO.bookSeats in your old BusSearchPanel — reuse it here)
    }

    private void orderFood() {
        JOptionPane.showMessageDialog(this, "Food ordering logic goes here!");
        // (Reuse your FoodOrderPanel here)
    }
}
