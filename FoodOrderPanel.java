package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.FoodMenuDAO;
import dao.FoodOrderDAO;
import model.FoodItem;
import java.util.List;

/**
 * UI window for browsing the bus-route food menu and placing an order
 * that is tied to a specific booking.
 */
public class FoodOrderPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    private final int busId;
    private final int userId;
    private final String deliveryStop;
    private final int bookingId; // links the food order to a booking
    private final String arrivalTime; // <-- NEW: time bus reaches delivery stop

    /**
     * Constructor for FoodOrderPanel
     *
     * @param userId       Logged-in user
     * @param busId        Bus on which the order will be delivered
     * @param deliveryStop Stop where the food will be handed over
     * @param bookingId    Booking ID for which food is ordered
     * @param arrivalTime  Expected time of bus arrival at the delivery stop
     */
    public FoodOrderPanel(int userId,
                          int busId,
                          String deliveryStop,
                          int bookingId,
                          String arrivalTime) {
        this.userId = userId;
        this.busId = busId;
        this.deliveryStop = deliveryStop;
        this.bookingId = bookingId;
        this.arrivalTime = arrivalTime;

        setTitle("🍽  Order Food for Your Trip");
        setSize(500, 400);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // ---- Table to show menu items ----
        String[] columns = {"Food ID", "Name", "Category", "Price (₹)"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // make table read-only
            }
        };
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 30, 420, 200);
        add(scroll);

        // ---- Order button ----
        JButton btnOrder = new JButton("Order Selected Food");
        btnOrder.setBounds(150, 260, 200, 40);
        add(btnOrder);

        // Load the food menu from DB
        loadMenu();

        // Button action
        btnOrder.addActionListener(e -> handleOrder());

        setVisible(true);
    }

    /** Load food items from DB into the table. */
    private void loadMenu() {
        model.setRowCount(0);
        List<FoodItem> menu = FoodMenuDAO.getAllFoodItems();
        for (FoodItem f : menu) {
            model.addRow(new Object[]{
                f.getId(),
                f.getName(),
                f.getCategory(),
                f.getPrice()
            });
        }
    }

    /** Handle placing an order for the currently selected food item. */
    private void handleOrder() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠ Please select a food item!");
            return;
        }

        int foodId = ((Number) model.getValueAt(row, 0)).intValue();
        String foodName = (String) model.getValueAt(row, 1);
        double price = ((Number) model.getValueAt(row, 3)).doubleValue();

        // Ask for quantity
        String qtyInput = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (qtyInput == null) return; // user cancelled

        int quantity;
        try {
            quantity = Integer.parseInt(qtyInput.trim());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⚠ Invalid quantity!");
            return;
        }

        double total = price * quantity;

        // ✅ Confirm order details including arrival time
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Confirm Order:\n" +
            "🍴 Food: " + foodName +
            "\n📦 Quantity: " + quantity +
            "\n🚌 Delivery Stop: " + deliveryStop +
            "\n⏰ Bus Arrival at Stop: " + arrivalTime +   // <--- new line
            "\n💰 Total Price: ₹" + total,
            "Confirm Order",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = FoodOrderDAO.placeOrder(
                userId, busId, foodId, quantity, deliveryStop, bookingId
            );
            JOptionPane.showMessageDialog(
                this,
                success ? "✅ Food Ordered Successfully!" : "❌ Error placing order."
            );
        }
    }
}
