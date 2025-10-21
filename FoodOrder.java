package model;

import java.time.LocalDate;

/**
 * Represents a food order placed by a passenger during a bus journey.
 * Combines booking, bus, and user info for easy display in the AdminPanel.
 */
public class FoodOrder {

    // ---- Core DB fields ----
    private int orderId;          // Unique order ID
    private int busId;            // Bus associated with the order
    private int userId;           // User who placed the order
    private int bookingId;        // Booking associated with the order
    private int foodId;           // Food item ID
    private int quantity;         // Quantity ordered
    private String deliveryStop;  // Delivery stop name

    // ---- Extra display fields ----
    private String foodName;      // Name of the food item
    private double price;         // Price per single item
    private String busName;       // Name of the bus

    // ---- Customer info for admin reports ----
    private String customerName;  // Passenger name
    private String phone;         // Passenger phone
    private String email;         // Passenger email
    private LocalDate orderDate;  // Date the order was placed

    // --------------------------------------------------
    // Getters & Setters
    // --------------------------------------------------
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDeliveryStop() { return deliveryStop; }
    public void setDeliveryStop(String deliveryStop) { this.deliveryStop = deliveryStop; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    // --------------------------------------------------
    // Convenience Methods
    // --------------------------------------------------
    /** Returns the total amount for this order */
    public double getTotalAmount() {
        return quantity * price;
    }

    // --------------------------------------------------
    // Aliases for AdminPanel compatibility
    // --------------------------------------------------
    public String getUserName() { return getCustomerName(); }
    public String getUserPhone() { return getPhone(); }
    public String getUserEmail() { return getEmail(); }

    @Override
    public String toString() {
        return "Order ID: " + orderId +
               ", Customer: " + (customerName != null ? customerName : "N/A") +
               ", Bus: " + (busName != null ? busName : "N/A") +
               ", Food: " + (foodName != null ? foodName : "N/A") +
               ", Qty: " + quantity +
               ", Delivery Stop: " + deliveryStop +
               ", Price/item: ₹" + price +
               ", Total: ₹" + getTotalAmount() +
               (orderDate != null ? ", Date: " + orderDate : "");
    }
}
