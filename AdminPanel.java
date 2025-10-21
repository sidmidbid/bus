package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import dao.*;
import model.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class AdminPanel extends JFrame {

    private JTable busTable, reportTable, bookingTable, foodTable;
    private DefaultTableModel busModel, reportModel, bookingModel, foodModel;
    private JTabbedPane tabbedPane;

    public AdminPanel() {
        setTitle("Bus Booking System - Admin Dashboard");
        setSize(1600, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        getContentPane().setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout());

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main Content with Tabs
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(new Color(248, 250, 252));
        mainContent.setBorder(new EmptyBorder(20, 30, 30, 30));

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(new Color(71, 85, 105));

        tabbedPane.addTab("🚌 Bus Management", createBusManagementPanel());
        tabbedPane.addTab("📋 Bus Bookings", createBookingsPanel());
        tabbedPane.addTab("🍽️ Food Orders", createFoodOrdersPanel());
        tabbedPane.addTab("💰 Revenue Report", createReportsPanel());

        mainContent.add(tabbedPane, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);

        refreshBusTable();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel leftSection = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftSection.setBackground(new Color(15, 23, 42));

        JLabel iconLabel = new JLabel("🔧");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        leftSection.add(iconLabel);

        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        leftSection.add(titleLabel);

        JPanel rightSection = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightSection.setBackground(new Color(15, 23, 42));

        JButton btnLogout = createHeaderButton("Logout", "🚪");
        btnLogout.addActionListener(e -> handleLogout());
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

    private JPanel createBusManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        actionPanel.setBackground(Color.WHITE);

        JButton btnAdd = createActionButton("Add Bus", new Color(16, 185, 129));
        JButton btnUpdate = createActionButton("Update Bus", new Color(59, 130, 246));
        JButton btnDelete = createActionButton("Delete Bus", new Color(239, 68, 68));
        JButton btnRefresh = createActionButton("Refresh", new Color(107, 114, 128));

        btnAdd.addActionListener(e -> showAddDialog());
        btnUpdate.addActionListener(e -> showUpdateDialog());
        btnDelete.addActionListener(e -> showDeleteDialog());
        btnRefresh.addActionListener(e -> refreshBusTable());

        actionPanel.add(btnAdd);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);

        panel.add(actionPanel, BorderLayout.NORTH);

        // Table
        String[] busColumns = {
                "ID", "Name", "Type", "Seats", "Origin", "Destination",
                "Departure", "Arrival", "Route", "Distance", "Fare/km"
        };
        busModel = new DefaultTableModel(busColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        busTable = createStyledTable(busModel);
        JScrollPane scroll = new JScrollPane(busTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton btnRefresh = createActionButton("Refresh Bookings", new Color(59, 130, 246));
        btnRefresh.addActionListener(e -> refreshBookingTable());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(btnRefresh);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] bookingColumns = {
                "Booking ID", "User ID", "Bus Name", "Origin", "Destination",
                "Seats", "Seat Numbers", "Fare", "Journey Date"
        };
        bookingModel = new DefaultTableModel(bookingColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingTable = createStyledTable(bookingModel);
        JScrollPane scroll = new JScrollPane(bookingTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        panel.add(scroll, BorderLayout.CENTER);

        refreshBookingTable();

        return panel;
    }

    private JPanel createFoodOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton btnRefresh = createActionButton("Refresh Orders", new Color(59, 130, 246));
        btnRefresh.addActionListener(e -> refreshFoodTable());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(btnRefresh);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] foodColumns = {
                "Order ID", "Item", "Price", "Quantity",
                "Customer Name", "Phone", "Email", "Total Amount", "Order Date"
        };
        foodModel = new DefaultTableModel(foodColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        foodTable = createStyledTable(foodModel);
        JScrollPane scroll = new JScrollPane(foodTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        panel.add(scroll, BorderLayout.CENTER);

        refreshFoodTable();

        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton btnRefresh = createActionButton("Refresh Report", new Color(59, 130, 246));
        btnRefresh.addActionListener(e -> refreshReports());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(btnRefresh);
        panel.add(topPanel, BorderLayout.NORTH);

        // Revenue cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(cardsPanel, BorderLayout.NORTH);

        String[] reportColumns = {"Category", "Total Revenue"};
        reportModel = new DefaultTableModel(reportColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reportTable = createStyledTable(reportModel);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        reportTable.setRowHeight(60);
        
        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        panel.add(scroll, BorderLayout.CENTER);

        refreshReports();

        return panel;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(40);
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

        return table;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));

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

    private void refreshBusTable() {
        busModel.setRowCount(0);
        List<Bus> buses = BusDAO.getAllBuses();

        for (Bus b : buses) {
            String origin = b.getOrigin();
            String destination = b.getDestination();
            if ((origin == null || origin.isEmpty()) || (destination == null || destination.isEmpty())) {
                if (b.getRoute() != null && b.getRoute().contains("-")) {
                    String[] parts = b.getRoute().split("-", 2);
                    origin = parts[0].trim();
                    destination = parts[1].trim();
                }
            }

            List<Stop> stops = BusDAO.getStopsForBus(b.getBusId());
            String departure = "N/A";
            String arrival = "N/A";
            if (!stops.isEmpty()) {
                for (Stop s : stops) {
                    if (s.getStopName().equalsIgnoreCase(origin)) departure = s.getDepartureTime();
                    if (s.getStopName().equalsIgnoreCase(destination)) arrival = s.getArrivalTime();
                }
            }

            int distance = b.getTotalDistance();
            if (distance <= 0 && stops.size() >= 2) {
                distance = Math.abs(stops.get(stops.size() - 1).getDistanceFromStart()
                        - stops.get(0).getDistanceFromStart());
            }

            double farePerKm = b.getFarePerKm();
            if (farePerKm <= 0) farePerKm = computeFarePerKm(b.getBusName());

            busModel.addRow(new Object[]{
                    b.getBusId(), b.getBusName(), b.getBusType(), b.getSeats(),
                    origin, destination, departure, arrival, b.getRoute(),
                    distance, String.format("%.2f", farePerKm)
            });
        }
    }

    private double computeFarePerKm(String nameRaw) {
        if (nameRaw == null) return 1.0;
        String n = nameRaw.toLowerCase(Locale.ROOT);
        if (n.contains("fast passenger") || n.contains("superfast")) return 1.25;
        if (n.contains("a/c sleeper") || n.contains("ac sleeper") || n.contains("ac multi") || n.contains("multi axle"))
            return 2.5;
        if (n.contains("low floor") || n.contains("ac premium superfast") || n.contains("minnal super deluxe")
                || n.contains("super deluxe air bus") || n.contains("air bus") || n.contains("airbus") || n.contains("deluxe"))
            return 2.0;
        return 1.0;
    }

    private void refreshBookingTable() {
        bookingModel.setRowCount(0);
        List<Booking> bookings = BookingDAO.getAllBookings();
        for (Booking b : bookings) {
            String busName = "N/A";
            if (b.getBusId() > 0) {
                Bus bus = BusDAO.getBusById(b.getBusId());
                if (bus != null) busName = bus.getBusName();
            }
            bookingModel.addRow(new Object[]{
                    b.getBookingId(), b.getUserId(), busName, b.getOrigin(), b.getDestination(),
                    b.getSeats(), b.getSeatNumbers(), b.getFare(), b.getJourneyDate()
            });
        }
    }

    private void refreshFoodTable() {
        foodModel.setRowCount(0);
        List<FoodOrder> orders = FoodOrderDAO.getAllFoodOrders();
        for (FoodOrder o : orders) {
            foodModel.addRow(new Object[]{
                    o.getOrderId(), o.getFoodName(), o.getPrice(), o.getQuantity(),
                    o.getUserName(), o.getUserPhone(), o.getUserEmail(),
                    String.format("%.2f", o.getPrice() * o.getQuantity()), o.getOrderDate()
            });
        }
    }

    private void refreshReports() {
        reportModel.setRowCount(0);
        double totalBusCash = BookingDAO.getTotalBusRevenue();
        double totalFoodCash = FoodOrderDAO.getTotalFoodRevenue();
        double totalRevenue = totalBusCash + totalFoodCash;
        
        reportModel.addRow(new Object[]{"Bus Bookings", "₹" + String.format("%.2f", totalBusCash)});
        reportModel.addRow(new Object[]{"Food Orders", "₹" + String.format("%.2f", totalFoodCash)});
        reportModel.addRow(new Object[]{"Total Revenue", "₹" + String.format("%.2f", totalRevenue)});
    }

    private void showAddDialog() {
        AddEditBusDialog dialog = new AddEditBusDialog(this, null);
        dialog.setVisible(true);
        refreshBusTable();
    }

    private void showUpdateDialog() {
        int selectedRow = busTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a bus to update.");
            return;
        }
        int busId = (int) busModel.getValueAt(selectedRow, 0);
        System.out.println("Selected busid = " + busId);
        Bus bus = BusDAO.getBusById(busId);
        if (bus != null) {
            AddEditBusDialog dialog = new AddEditBusDialog(this, bus);
            dialog.setVisible(true);
            refreshBusTable();
        }
    }

    private void showDeleteDialog() {
        int selectedRow = busTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a bus to delete.");
            return;
        }
        Long busId = Long.parseLong( busModel.getValueAt(selectedRow, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this bus?",
                "Delete Bus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (BusDAO.deleteBus(busId)) {
                JOptionPane.showMessageDialog(this, "Bus deleted successfully!");
                refreshBusTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete bus.");
            }
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginGUI();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminPanel::new);
    }
}