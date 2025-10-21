package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.BusDAO;
import dao.BusStopDAO;
import model.Bus;
import model.BusStop;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AddEditBusDialog extends JDialog {

    private JTextField tfName, tfType, tfSeats, tfRoute, tfFarePerKm, tfDistance;
    private JComboBox<String> cmbOrigin, cmbDestination;
    private JTextField tfDeparture, tfArrival;
    private JButton btnSave, btnCancel;
    private JTable stopsTable;
    private DefaultTableModel stopsModel;
    private JButton btnAddStop, btnRemoveStop;

    private Bus bus; // null for add, existing bus for edit
    private boolean saved = false;

    // Constructor for Frame parent (AdminPanel)
    public AddEditBusDialog(Frame parent, Bus bus) {
        super(parent, true);
        this.bus = bus;
        initDialog();
    }

    // Constructor for Window parent (standalone)
    public AddEditBusDialog(Window parent, Bus bus) {
        super(parent, ModalityType.APPLICATION_MODAL);
        this.bus = bus;
        initDialog();
    }

    private void initDialog() {
        setTitle(bus == null ? "Add Bus" : "Edit Bus - " + (bus != null ? bus.getBusName() : ""));
        setSize(900, 700);
        setLayout(null);
        setLocationRelativeTo(getParent());

        initComponents();
        loadAllStops(); // Load stops for dropdowns
        
        if (bus != null) {
            populateFields();
            loadBusStops(); // Load stops from bus_stops table
        }
    }

    private void initComponents() {
        int yPos = 20;
        int labelX = 20;
        int fieldX = 150;
        int fieldWidth = 250;
        int rowHeight = 35;

        // Bus Name
        addLabel("Bus Name:", labelX, yPos);
        tfName = new JTextField();
        tfName.setBounds(fieldX, yPos, fieldWidth, 25);
        add(tfName);
        yPos += rowHeight;

        // Bus Type
        addLabel("Bus Type:", labelX, yPos);
        tfType = new JTextField();
        tfType.setBounds(fieldX, yPos, fieldWidth, 25);
        add(tfType);
        yPos += rowHeight;

        // Seats
        addLabel("Seats:", labelX, yPos);
        tfSeats = new JTextField();
        tfSeats.setBounds(fieldX, yPos, fieldWidth, 25);
        add(tfSeats);
        yPos += rowHeight;

        // Route
        addLabel("Route:", labelX, yPos);
        tfRoute = new JTextField();
        tfRoute.setBounds(fieldX, yPos, fieldWidth, 25);
        tfRoute.setToolTipText("Format: Origin - Destination (e.g., Trivandrum - Bangalore)");
        add(tfRoute);
        
        // Auto-update origin & destination from route
        tfRoute.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateOriginDestinationFromRoute();
            }
        });
        yPos += rowHeight;

        // Origin (Dropdown)
        addLabel("Origin:", labelX, yPos);
        cmbOrigin = new JComboBox<>();
        cmbOrigin.setEditable(true);
        cmbOrigin.setBounds(fieldX, yPos, fieldWidth, 25);
        add(cmbOrigin);
        yPos += rowHeight;

        // Destination (Dropdown)
        addLabel("Destination:", labelX, yPos);
        cmbDestination = new JComboBox<>();
        cmbDestination.setEditable(true);
        cmbDestination.setBounds(fieldX, yPos, fieldWidth, 25);
        add(cmbDestination);
        yPos += rowHeight;

        // Departure Time
        addLabel("Departure Time:", labelX, yPos);
        tfDeparture = new JTextField();
        tfDeparture.setBounds(fieldX, yPos, fieldWidth, 25);
        tfDeparture.setToolTipText("Format: HH:MM (e.g., 08:30)");
        add(tfDeparture);
        yPos += rowHeight;

        // Arrival Time
        addLabel("Arrival Time:", labelX, yPos);
        tfArrival = new JTextField();
        tfArrival.setBounds(fieldX, yPos, fieldWidth, 25);
        tfArrival.setToolTipText("Format: HH:MM (e.g., 14:30)");
        add(tfArrival);
        yPos += rowHeight;

        // Fare per KM
        addLabel("Fare/km:", labelX, yPos);
        tfFarePerKm = new JTextField("1.5");
        tfFarePerKm.setBounds(fieldX, yPos, fieldWidth, 25);
        add(tfFarePerKm);
        yPos += rowHeight;

        // Total Distance
        addLabel("Total Distance:", labelX, yPos);
        tfDistance = new JTextField("0");
        tfDistance.setBounds(fieldX, yPos, fieldWidth, 25);
        tfDistance.setToolTipText("Will be calculated from stops if left as 0");
        add(tfDistance);
        yPos += rowHeight;

        // Stops Section
        JLabel lblStops = new JLabel("Bus Stops:");
        lblStops.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStops.setBounds(labelX, yPos, 200, 25);
        add(lblStops);
        yPos += 30;

        // Stops Table
        stopsModel = new DefaultTableModel(
            new String[]{"Stop Name", "Arrival Time (HH:MM)", "Distance from Start (km)"}, 0);
        stopsTable = new JTable(stopsModel);
        JScrollPane stopsScroll = new JScrollPane(stopsTable);
        stopsScroll.setBounds(20, yPos, 620, 180);
        add(stopsScroll);

        // Buttons for stops
        btnAddStop = new JButton("Add Stop");
        btnAddStop.setBounds(660, yPos, 120, 30);
        add(btnAddStop);
        btnAddStop.addActionListener(e -> stopsModel.addRow(new Object[]{"", "00:00", "0"}));

        btnRemoveStop = new JButton("Remove Stop");
        btnRemoveStop.setBounds(660, yPos + 40, 120, 30);
        add(btnRemoveStop);
        btnRemoveStop.addActionListener(e -> {
            int row = stopsTable.getSelectedRow();
            if (row >= 0) stopsModel.removeRow(row);
        });

        yPos += 200;

        // Save & Cancel buttons
        btnSave = new JButton("Save Bus");
        btnSave.setBounds(250, yPos, 150, 35);
        btnSave.setBackground(new Color(16, 185, 129));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        add(btnSave);

        btnCancel = new JButton("Cancel");
        btnCancel.setBounds(420, yPos, 150, 35);
        btnCancel.setBackground(new Color(239, 68, 68));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        add(btnCancel);

        btnSave.addActionListener(e -> saveBus());
        btnCancel.addActionListener(e -> dispose());
    }

    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setBounds(x, y, 120, 25);
        add(label);
    }

    private void loadAllStops() {
        List<String> allStops = BusStopDAO.getAllStops();
        cmbOrigin.removeAllItems();
        cmbDestination.removeAllItems();
        
        for (String stop : allStops) {
            cmbOrigin.addItem(stop);
            cmbDestination.addItem(stop);
        }
    }

    private void populateFields() {
        tfName.setText(bus.getBusName());
        tfType.setText(bus.getBusType() != null ? bus.getBusType() : "");
        tfSeats.setText(String.valueOf(bus.getSeats()));
        tfRoute.setText(bus.getRoute() != null ? bus.getRoute() : "");
        
        // Set origin/destination in dropdowns
        String origin = bus.getOrigin();
        String destination = bus.getDestination();
        
        // If origin/destination are null, try to parse from route
        if ((origin == null || origin.isEmpty()) && bus.getRoute() != null && bus.getRoute().contains("-")) {
            String[] parts = bus.getRoute().split("-", 2);
            origin = parts[0].trim();
            destination = parts[1].trim();
        }
        
        if (origin != null && !origin.isEmpty()) {
            cmbOrigin.setSelectedItem(origin);
        }
        if (destination != null && !destination.isEmpty()) {
            cmbDestination.setSelectedItem(destination);
        }
        
        tfDeparture.setText(bus.getDepartureTime() != null ? bus.getDepartureTime() : "");
        tfArrival.setText(bus.getArrivalTime() != null ? bus.getArrivalTime() : "");
        tfFarePerKm.setText(String.valueOf(bus.getFarePerKm() > 0 ? bus.getFarePerKm() : 1.5));
        tfDistance.setText(String.valueOf(bus.getTotalDistance()));
    }

    private void loadBusStops() {
        stopsModel.setRowCount(0);
        List<BusStop> stops = BusStopDAO.getStopsByBus(bus.getBusId());
        
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (BusStop stop : stops) {
            String arrivalTime = stop.getArrivalTime() != null 
                ? stop.getArrivalTime()
                : "00:00";
            
            stopsModel.addRow(new Object[]{
                stop.getStopName(),
                arrivalTime,
                stop.getDistanceFromStart()
            });
        }
    }

    private void updateOriginDestinationFromRoute() {
        String route = tfRoute.getText().trim();
        if (route.contains("-")) {
            String[] parts = route.split("-", 2);
            String origin = parts[0].trim();
            String destination = parts[1].trim();
            
            cmbOrigin.setSelectedItem(origin);
            cmbDestination.setSelectedItem(destination);
        }
    }

    private void saveBus() {
        try {
            // Validation
            if (tfName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Bus name is required!");
                return;
            }
            if (tfType.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Bus type is required!");
                return;
            }

            if (bus == null) {
                bus = new Bus(); // Create new bus
            }
            
            bus.setBusName(tfName.getText().trim());
            bus.setBusType(tfType.getText().trim());
            bus.setSeats(Integer.parseInt(tfSeats.getText().trim()));
            
            String origin = cmbOrigin.getSelectedItem() != null 
                ? cmbOrigin.getSelectedItem().toString().trim() 
                : "";
            String destination = cmbDestination.getSelectedItem() != null 
                ? cmbDestination.getSelectedItem().toString().trim() 
                : "";
                
            bus.setOrigin(origin);
            bus.setDestination(destination);
            bus.setRoute(tfRoute.getText().trim());
            bus.setDepartureTime(tfDeparture.getText().trim());
            bus.setArrivalTime(tfArrival.getText().trim());
            bus.setFarePerKm(Double.parseDouble(tfFarePerKm.getText().trim()));
            
            // Calculate total distance from stops if not manually set
            int totalDistance = Integer.parseInt(tfDistance.getText().trim());
            if (totalDistance == 0 && stopsModel.getRowCount() > 0) {
                int lastRow = stopsModel.getRowCount() - 1;
                Object distObj = stopsModel.getValueAt(lastRow, 2);
                totalDistance = Integer.parseInt(distObj.toString());
            }
            bus.setTotalDistance(totalDistance);

            // Convert stops table to string format (for backward compatibility with buses.stops column)
            StringBuilder stopsStr = new StringBuilder();
            List<BusStop> bsList = new ArrayList<BusStop>();
            for (int i = 0; i < stopsModel.getRowCount(); i++) {
                String name = String.valueOf(stopsModel.getValueAt(i, 0));
                String time = String.valueOf(stopsModel.getValueAt(i, 1));
                Integer km = Integer.parseInt(String.valueOf(stopsModel.getValueAt(i, 2)));
                
                BusStop bs = new BusStop();
                bs.setStopName(name); 
                bs.setArrivalTime(time);
                bs.setDistanceFromStart(km);
                bsList.add(bs);
                
                
                if (name != null && !name.trim().isEmpty() && !"null".equals(name)) {
                    if (stopsStr.length() > 0) stopsStr.append(";");
                    stopsStr.append(name.trim()).append("|")
                           .append(time.trim()).append("|")
                           .append(km.toString().trim());
                }
            }
            bus.setStops(stopsStr.toString());

            long busIdFromDb;
            if (bus.getBusId() == 0) {
            	System.out.println("Adding new bus");
            	busIdFromDb = BusDAO.addBus(bus);
            } else {
            	System.out.println("Updating bus");
            	busIdFromDb = BusDAO.updateBus(bus);
            }
            boolean deleted = BusStopDAO.deleteBusStops(busIdFromDb);
            System.out.println("DELETED STATUS = " + deleted);
            if( busIdFromDb>0) {
               for(BusStop eachbs : bsList) {
                	BusStopDAO.addBusStop(busIdFromDb, eachbs);
                }
               saved = true;
               JOptionPane.showMessageDialog(this, "Bus saved successfully!");
               dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save bus to database.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numbers for:\n- Seats\n- Fare/km\n- Distance\n- Stop distances");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public boolean isSaved() {
        return saved;
    }
}