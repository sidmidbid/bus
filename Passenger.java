package model;

/**
 * Represents a single passenger record linked to a booking.
 */
public class Passenger {

    private int id;         // Primary key in passengers table
    private int bookingId;  // Foreign key -> bookings.bookingId
    private int busId;      // Bus on which the passenger travels
    private String name;
    private String gender;
    private int age;
    private String phone;

    // ----- Constructors -----

    public Passenger() {
        // default constructor
    }

    public Passenger(int bookingId, int busId, String name, String gender, int age, String phone) {
        this.bookingId = bookingId;
        this.busId = busId;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.phone = phone;
    }

    // ----- Getters & Setters -----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getBusId() {
        return busId;
    }

    public void setBusId(int busId) {
        this.busId = busId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // ----- Optional -----
    @Override
    public String toString() {
        return "Passenger{" +
                "id=" + id +
                ", bookingId=" + bookingId +
                ", busId=" + busId +
                ", name='" + name + '\'' +
                ", gender='" + gender + '\'' +
                ", age=" + age +
                ", phone='" + phone + '\'' +
                '}';
    }
}
