package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import model.Bus;
import dao.BusDAO;

public class BusManagementPanel extends JPanel {

    private JTable busTable;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnRemove, btnRefresh;

    public BusManagementPanel() {
        setLayout(new BorderLayout());

        // ---------- Table ----------
        tableModel = new DefaultTableModel(new Object[]{
                "Bus ID", "Name", "Type", "Seats", "Origin", "Destination",
                "Departure", "Arrival", "Route", "Fare/km", "Distance", "Stops"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // table cells are not editable directly
            }
        };
        busTable = new JTable(tableModel);
        add(new JScrollPane(busTable), BorderLayout.CENTER);

        // ---------- Buttons ----------
        JPanel buttonPanel = new JPanel();
        btnAdd = new JButton("Add Bus");
        btnEdit = new JButton("Edit Bus");
        btnRemove = new JButton("Remove Bus");
        btnRefresh = new JButton("Refresh");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnRemove);
        buttonPanel.add(btnRefresh);
        add(buttonPanel, BorderLayout.SOUTH);

        // ---------- Actions ----------
        btnRemove.addActionListener(e -> removeSelectedBus());
        btnRefresh.addActionListener(e -> loadBuses());

        // Load buses initially
        loadBuses();
    }

    // ---------- Load buses from DB ----------
    private void loadBuses() {
        tableModel.setRowCount(0); // clear table
        List<Bus> buses = BusDAO.getAllBuses();
        for (Bus b : buses) {
            tableModel.addRow(new Object[]{
                    b.getBusId(), b.getBusName(), b.getBusType(), b.getSeats(),
                    b.getOrigin(), b.getDestination(), b.getDepartureTime(), b.getArrivalTime(),
                    b.getRoute(), b.getFarePerKm(), b.getTotalDistance(), b.getStops()
            });
        }
    }


    // ---------- Remove Bus ----------
    private void removeSelectedBus() {
        int row = busTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a bus to remove.");
            return;
        }
        int busId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this bus?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (BusDAO.deleteBus(busId)) {
                JOptionPane.showMessageDialog(this, "Bus deleted successfully!");
                loadBuses();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete bus.");
            }
        }
    }
}
