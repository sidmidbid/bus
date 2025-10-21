package ui;

import javax.swing.*;
import dao.BusStopDAO;
import java.time.LocalDate;
import java.util.List;

public class TripSelectionFrame extends JFrame {

    private final int userId;
    private JComboBox<String> cmbOrigin, cmbDestination;
    private JTextField txtDate;

    public TripSelectionFrame(int userId) {
        this.userId = userId;
        setTitle("Select Trip");
        setSize(420, 230);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel lblOrigin = new JLabel("Origin:");
        lblOrigin.setBounds(20, 20, 80, 25);
        add(lblOrigin);

        cmbOrigin = new JComboBox<>();
        cmbOrigin.setBounds(110, 20, 260, 25);
        add(cmbOrigin);

        JLabel lblDest = new JLabel("Destination:");
        lblDest.setBounds(20, 60, 80, 25);
        add(lblDest);

        cmbDestination = new JComboBox<>();
        cmbDestination.setBounds(110, 60, 260, 25);
        add(cmbDestination);

        JLabel lblDate = new JLabel("Date (YYYY-MM-DD):");
        lblDate.setBounds(20, 100, 130, 25);
        add(lblDate);

        txtDate = new JTextField(LocalDate.now().toString());
        txtDate.setBounds(160, 100, 210, 25);
        add(txtDate);

        JButton btnSearch = new JButton("Search Buses");
        btnSearch.setBounds(130, 140, 140, 30);
        add(btnSearch);

        // Populate stop lists
        List<String> stops = BusStopDAO.getAllStops();
        for (String s : stops) {
            cmbOrigin.addItem(s);
            cmbDestination.addItem(s);
        }

        btnSearch.addActionListener(e -> {
            String origin = (String) cmbOrigin.getSelectedItem();
            String dest = (String) cmbDestination.getSelectedItem();
            String dateStr = txtDate.getText().trim();
            if (origin == null || dest == null) {
                JOptionPane.showMessageDialog(this, "Select origin & destination");
                return;
            }
            if (origin.equals(dest)) {
                JOptionPane.showMessageDialog(this, "Origin and destination cannot be the same");
                return;
            }
            // optionally validate date format
            try {
                LocalDate.parse(dateStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format (YYYY-MM-DD)");
                return;
            }

            // open results
            new BusResultsFrame(userId, origin, dest, dateStr);
            dispose();
        });

        setVisible(true);
    }
}
