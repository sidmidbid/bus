package model;

import java.util.Objects;

public class BusStop {
    private int stopId;
    private int busId;
    private String stopName;
    private int stopOrder;
    private int distanceFromLast;   // distance from previous stop
    private int distanceFromStart;  // total distance from start
    private String arrivalTime;  // arrival time at stop
    private String departureTime; // departure time from stop

    public BusStop() {}

    public BusStop(int stopId, int busId, String stopName, int stopOrder,
                   int distanceFromLast, int distanceFromStart,
                   String arrivalTime, String departureTime) {
        this.stopId = stopId;
        this.busId = busId;
        this.stopName = stopName;
        this.stopOrder = stopOrder;
        this.distanceFromLast = distanceFromLast;
        this.distanceFromStart = distanceFromStart;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
    }

    // Getters and Setters
    public int getStopId() { return stopId; }
    public void setStopId(int stopId) { this.stopId = stopId; }

    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }

    public int getStopOrder() { return stopOrder; }
    public void setStopOrder(int stopOrder) { this.stopOrder = stopOrder; }

    public int getDistanceFromLast() { return distanceFromLast; }
    public void setDistanceFromLast(int distanceFromLast) { this.distanceFromLast = distanceFromLast; }

    public int getDistanceFromStart() { return distanceFromStart; }
    public void setDistanceFromStart(int distanceFromStart) { this.distanceFromStart = distanceFromStart; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    @Override
    public String toString() { return stopName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BusStop)) return false;
        BusStop busStop = (BusStop) o;
        return stopId == busStop.stopId && busId == busStop.busId;
    }

    @Override
    public int hashCode() { return Objects.hash(stopId, busId); }
}
