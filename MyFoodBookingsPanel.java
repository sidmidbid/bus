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

public class MyFoodBookingsPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int userId;

    public MyFoodBookingsPanel(int userId) {
        this.userId = userId;

        setTitle("My Food Bookings");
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
        btnRefresh.setBounds(400, 300, 200, 35);
        add(btnRefresh);

        loadFoodBookings();

        btnRefresh.addActionListener(e -> loadFoodBookings());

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
}
