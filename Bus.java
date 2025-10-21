package model;

public class Bus {

    // ---------- Fields ----------
    private int busId;
    private String busName;
    private String busType;
    private int seats;
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private String route;
    private double farePerKm;           // fare charged per kilometre
    private int totalDistance;          // total distance of the route
    private String stops;               // JSON string representing stops with distance and time

    // Extra field to store a computed/flat fare if needed by UI
    private double fare;

    // ---------- Constructors ----------
    public Bus() { }

    public Bus(int busId,
               String busName,
               String busType,
               int seats,
               String origin,
               String destination,
               String departureTime,
               String arrivalTime,
               String route,
               double farePerKm,
               int totalDistance,
               String stops) {

        this.busId = busId;
        this.busName = busName;
        this.busType = busType;
        this.seats = seats;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.route = route;
        this.farePerKm = farePerKm;
        this.totalDistance = totalDistance;
        this.stops = stops;
    }

    // ---------- Getters & Setters ----------
    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }

    public String getBusType() { return busType; }
    public void setBusType(String busType) { this.busType = busType; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public double getFarePerKm() { return farePerKm; }
    public void setFarePerKm(double farePerKm) { this.farePerKm = farePerKm; }

    public int getTotalDistance() { return totalDistance; }
    public void setTotalDistance(int totalDistance) { this.totalDistance = totalDistance; }

    public String getStops() { return stops; }
    public void setStops(String stops) { this.stops = stops; }

    // ---------- Convenience Methods ----------
    /** Return the total distance in km (alias for getTotalDistance). */
    public int getDistanceKm() {
        return totalDistance;
    }

    /** Get the current total fare value (may be set by UI/business logic). */
    public double getFare() {
        return fare;
    }

    /** Set a computed/flat fare for this bus instance. */
    public void setFare(double fare) {
        this.fare = fare;
    }

    // ---------- Utility ----------
    @Override
    public String toString() {
        return busName + " (" + busType + ") - " + origin + " → " + destination +
               ", Seats: " + seats + ", Departure: " + departureTime + ", Arrival: " + arrivalTime;
    }
}
