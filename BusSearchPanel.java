package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import dao.*;
import model.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BusSearchPanel extends JFrame {

    private final int userId;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cmbOrigin, cmbDestination;
    private JTextField txtDate;
    private JPanel headerPanel, searchPanel, tablePanel, actionPanel;

    public BusSearchPanel(int userId) {
        this.userId = userId;

        setTitle("Bus Booking System");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        getContentPane().setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout(0, 0));

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        // Header
        headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main Content
        JPanel mainContent = new JPanel(new BorderLayout(20, 20));
        mainContent.setBackground(new Color(248, 250, 252));
        mainContent.setBorder(new EmptyBorder(20, 30, 30, 30));

        // Search Panel
        searchPanel = createSearchPanel();
        mainContent.add(searchPanel, BorderLayout.NORTH);

        // Table Panel
        tablePanel = createTablePanel();
        mainContent.add(tablePanel, BorderLayout.CENTER);

        // Action Panel
        actionPanel = createActionPanel();
        mainContent.add(actionPanel, BorderLayout.SOUTH);

        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel leftSection = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftSection.setBackground(new Color(15, 23, 42));

        JLabel iconLabel = new JLabel("🚌");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        leftSection.add(iconLabel);

        JLabel titleLabel = new JLabel("Bus Booking System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        leftSection.add(titleLabel);

        JPanel rightSection = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightSection.setBackground(new Color(15, 23, 42));

        JButton btnMyBookings = createHeaderButton("My Bookings", "📋");
        JButton btnMyFoodOrders = createHeaderButton("Food Orders", "🍽️");
        JButton btnLogout = createHeaderButton("Logout", "🚪");

        btnMyBookings.addActionListener(e -> new MyBookingsPanel(userId));
        btnMyFoodOrders.addActionListener(e -> new MyFoodBookingsPanel(userId));
        btnLogout.addActionListener(e -> handleLogout());

        rightSection.add(btnMyBookings);
        rightSection.add(btnMyFoodOrders);
        rightSection.add(btnLogout);

        header.add(leftSection, BorderLayout.WEST);
        header.add(rightSection, BorderLayout.EAST);

        return header;
    }

    private JButton createHeaderButton(String text, String emoji) {
        JButton btn = new JButton(emoji + " " + text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(30, 41, 59));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(51, 65, 85));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(30, 41, 59));
            }
        });

        return btn;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(25, 30, 25, 30)
        ));

        JLabel titleLabel = new JLabel("Search Buses");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titleLabel);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel formPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        formPanel.setBackground(Color.WHITE);
        formPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        formPanel.add(createInputGroup("From", cmbOrigin = createStyledComboBox()));
        formPanel.add(createInputGroup("To", cmbDestination = createStyledComboBox()));
        formPanel.add(createInputGroup("Date", txtDate = createStyledTextField(LocalDate.now().toString())));

        JButton btnSearch = new JButton("Search Buses");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setBackground(new Color(37, 99, 235));
        btnSearch.setFocusPainted(false);
        btnSearch.setBorderPainted(false);
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.addActionListener(e -> searchBuses());

        btnSearch.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSearch.setBackground(new Color(29, 78, 216));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSearch.setBackground(new Color(37, 99, 235));
            }
        });

        formPanel.add(btnSearch);

        panel.add(formPanel);

        loadStops();

        return panel;
    }

    private JPanel createInputGroup(String label, JComponent component) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(lbl);

        group.add(Box.createRigidArea(new Dimension(0, 8)));

        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(component);

        return group;
    }

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> cmb = new JComboBox<>();
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cmb.setBackground(Color.WHITE);
        return cmb;
    }

    private JTextField createStyledTextField(String text) {
        JTextField txt = new JTextField(text);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return txt;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(0, 0, 0, 0)
        ));

        String[] columns = {
                "Bus ID", "Bus Name", "Type", "Seats", "From", "To",
                "Departure", "Arrival", "Distance", "Fare"
        };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(45);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(new Color(30, 41, 59));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(new Color(71, 85, 105));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setBackground(new Color(248, 250, 252));

        JButton btnBook = createActionButton("Book Selected Bus", new Color(16, 185, 129));
        JButton btnOrderFood = createActionButton("Order Food", new Color(245, 158, 11));
        JButton btnCancelBooking = createActionButton("Cancel Booking", new Color(239, 68, 68));
        JButton btnCancelFood = createActionButton("Cancel Food Order", new Color(244, 63, 94));

        btnBook.addActionListener(e -> bookSelectedBus());
        btnOrderFood.addActionListener(e -> orderFood());
        btnCancelBooking.addActionListener(e -> new CancelBookingPanel(userId));
        btnCancelFood.addActionListener(e -> new CancelFoodBookingsPanel(userId));

        panel.add(btnBook);
        panel.add(btnOrderFood);
        panel.add(btnCancelBooking);
        panel.add(btnCancelFood);

        return panel;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 24, 12, 24));

        Color hoverColor = bgColor.darker();
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    private void loadStops() {
        List<String> stops = BusStopDAO.getAllStops();
        for (String s : stops) {
            cmbOrigin.addItem(s);
            cmbDestination.addItem(s);
        }
    }

    private void searchBuses() {
        String origin = (String) cmbOrigin.getSelectedItem();
        String destination = (String) cmbDestination.getSelectedItem();
        String dateStr = txtDate.getText().trim();
        System.out.println("Origin : " + origin);
        System.out.println("Destination : " + destination);
        System.out.println("Date : " + dateStr);
        if (origin != null && origin.equals(destination)) {
            JOptionPane.showMessageDialog(this, "Origin and destination cannot be the same!");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD");
            return;
        }

        model.setRowCount(0);
        List<Bus> buses = BusDAO.getAllBuses();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Bus bus : buses) {
            List<BusStop> busStops = BusStopDAO.getStopsByBus(bus.getBusId());
            System.out.println(bus.getBusId() + "--" + busStops.size());
            if(bus.getBusId()==37) {
            for (BusStop bs: busStops) {
            	System.out.println("--" + bs.getStopId());
            }
            
            
            }
            
            
            if (busStops == null || busStops.isEmpty()) continue;

            List<String> stopNames = busStops.stream().map(BusStop::getStopName).toList();
            if (stopNames.contains(origin) && stopNames.contains(destination)) {
                int originIndex = stopNames.indexOf(origin);
                int destIndex = stopNames.indexOf(destination);
                if (destIndex > originIndex) {
                    int distance = busStops.get(destIndex).getDistanceFromStart()
                            - busStops.get(originIndex).getDistanceFromStart();

                    double farePerKm = switch (bus.getBusType().toLowerCase()) {
                        case "ac" -> 2.5;
                        case "sleeper" -> 2.0;
                        case "volvo" -> 3.0;
                        default -> 1.5;
                    };
                    double fare = distance * farePerKm;

                    String depTime = busStops.get(originIndex).getArrivalTime() != null
                            ? busStops.get(originIndex).getArrivalTime() : "N/A";
                    String arrTime = busStops.get(destIndex).getArrivalTime() != null
                            ? busStops.get(destIndex).getArrivalTime() : "N/A";

                    model.addRow(new Object[]{
                            bus.getBusId(), bus.getBusName(), bus.getBusType(), bus.getSeats(),
                            origin, destination, depTime, arrTime, distance + " km",
                            "₹" + String.format("%.2f", fare)
                    });
                }
            }
        }
    }

    private void bookSelectedBus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bus first!");
            return;
        }

        int busId = (int) model.getValueAt(row, 0);
        String origin = (String) model.getValueAt(row, 4);
        String destination = (String) model.getValueAt(row, 5);
        String distanceStr = ((String) model.getValueAt(row, 8)).replace(" km", "");
        int distance = Integer.parseInt(distanceStr);
        String fareStr = ((String) model.getValueAt(row, 9)).replace("₹", "");
        double fare = Double.parseDouble(fareStr);

        String seatsInput = JOptionPane.showInputDialog(this, "Enter number of seats:");
        if (seatsInput == null) return;

        int seats;
        try {
            seats = Integer.parseInt(seatsInput);
            if (seats <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid seat number!");
            return;
        }

        LocalDate date = LocalDate.parse(txtDate.getText().trim());
        double totalFare = seats * fare;

        int bookingId = BookingDAO.bookSeats(userId, busId, 1, date, seats, origin, destination, distance, totalFare);

        if (bookingId > 0) {
            for (int i = 1; i <= seats; i++) {
                PassengerDetailsPanel pdp = new PassengerDetailsPanel(bookingId, busId, i);
                pdp.setModal(true);
                pdp.setVisible(true);
            }
            JOptionPane.showMessageDialog(this, "✅ Booking Successful!\nBooking ID: " + bookingId);
        } else {
            JOptionPane.showMessageDialog(this, "❌ Booking Failed!");
        }
    }

    private void orderFood() {
        List<Booking> myBookings = BookingDAO.getUserBookings(userId);
        if (myBookings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You haven't made any bookings yet!");
            return;
        }

        String[] bookingOptions = myBookings.stream()
                .map(b -> {
                    Bus bus = BusDAO.getBusById(b.getBusId());
                    String busName = bus != null ? bus.getBusName() : "Unknown";
                    return "Booking ID: " + b.getBookingId() + " | " + busName;
                })
                .toArray(String[]::new);

        String selected = (String) JOptionPane.showInputDialog(this, "Select booking:", "Order Food",
                JOptionPane.QUESTION_MESSAGE, null, bookingOptions, bookingOptions[0]);
        
        if (selected == null) return;

        int bookingId = Integer.parseInt(selected.split("\\|")[0].split(":")[1].trim());
        Booking booking = myBookings.stream().filter(b -> b.getBookingId() == bookingId).findFirst().orElse(null);

        if (booking != null) {
            List<BusStop> stops = BusStopDAO.getStopsByBus(booking.getBusId());
            if (stops != null && !stops.isEmpty()) {
                List<String> deliveryStops = stops.stream().map(BusStop::getStopName).toList();
                String deliveryStop = (String) JOptionPane.showInputDialog(this, "Select delivery stop:",
                        "Food Delivery", JOptionPane.QUESTION_MESSAGE, null,
                        deliveryStops.toArray(), deliveryStops.get(0));

                if (deliveryStop != null) {
                    String arrivalTime = stops.stream()
                            .filter(s -> s.getStopName().equals(deliveryStop) && s.getArrivalTime() != null)
                            .map(s -> s.getArrivalTime())
                            .findFirst().orElse("N/A");
                    new FoodOrderPanel(userId, booking.getBusId(), deliveryStop, booking.getBookingId(), arrivalTime);
                }
            }
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginGUI();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BusSearchPanel(1));
    }
}