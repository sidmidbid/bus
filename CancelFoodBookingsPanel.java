package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.FoodOrderDAO;
import dao.BusDAO;
import dao.FoodMenuDAO;
import model.FoodOrder;
import model.Bus;
import model.FoodItem;

import java.util.List;

public class CancelFoodBookingsPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int userId;

    public CancelFoodBookingsPanel(int userId) {
        this.userId = userId;

        setTitle("Cancel Food Bookings");
        setSize(1000, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {
                "Order ID", "Bus Name", "Food Name", "Quantity",
                "Price per Item", "Total Price", "Delivery Stop"
        };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 940, 250);
        add(scroll);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(200, 300, 150, 35);
        add(btnRefresh);

        JButton btnCancel = new JButton("Cancel Selected Order");
        btnCancel.setBounds(400, 300, 250, 35);
        add(btnCancel);

        loadFoodBookings();

        btnRefresh.addActionListener(e -> loadFoodBookings());
        btnCancel.addActionListener(e -> cancelSelectedOrder());

        setVisible(true);
    }

    private void loadFoodBookings() {
        model.setRowCount(0);
        List<FoodOrder> orders = FoodOrderDAO.getOrdersByUser(userId);

        for (FoodOrder order : orders) {
            Bus bus = BusDAO.getBusById(order.getBusId());
            FoodItem food = FoodMenuDAO.getFoodById(order.getFoodId());

            String busName = bus != null ? bus.getBusName() : "Unknown Bus";
            String foodName = food != null ? food.getName() : "Unknown Food";
            double price = food != null ? food.getPrice() : 0.0;
            double totalPrice = price * order.getQuantity();

            model.addRow(new Object[]{
                    order.getOrderId(),
                    busName,
                    foodName,
                    order.getQuantity(),
                    price,
                    totalPrice,
                    order.getDeliveryStop()
            });
        }
    }

    private void cancelSelectedOrder() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to cancel!");
            return;
        }

        int orderId = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this food order?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = FoodOrderDAO.cancelOrder(orderId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Food order canceled successfully!");
                loadFoodBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Error canceling food order.");
            }
        }
    }
}
