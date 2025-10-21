package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Bus;
import model.BusStop;

public class BusStopDAO {

    public static List<BusStop> getStopsByBus(int busId) {
        List<BusStop> stops = new ArrayList<>();
        String sql = "SELECT stop_id, bus_id, stop_name, stop_order, distance_from_last, distance_from_start, arrival_time " +
                     "FROM bus_stops WHERE bus_id = ? ORDER BY stop_order ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, busId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                BusStop stop = new BusStop();
                stop.setStopId(rs.getInt("stop_id"));
                stop.setBusId(rs.getInt("bus_id"));
                stop.setStopName(rs.getString("stop_name"));
                stop.setStopOrder(rs.getInt("stop_order"));
                stop.setDistanceFromLast(rs.getInt("distance_from_last"));
                stop.setDistanceFromStart(rs.getInt("distance_from_start"));

                Time sqlTime = rs.getTime("arrival_time");
                if (sqlTime != null) {
                    stop.setArrivalTime(sqlTime.toLocalTime().toString());
                }

                stops.add(stop);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return stops;
    }

    public static List<String> getAllStops() {
        List<String> stops = new ArrayList<>();
        String sql = "SELECT DISTINCT stop_name FROM bus_stops ORDER BY stop_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                stops.add(rs.getString("stop_name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return stops;
    }

    public static int getDistanceBetweenStops(int busId, String origin, String destination) {
        String sql = "SELECT ABS(s2.distance_from_start - s1.distance_from_start) AS distance " +
                     "FROM bus_stops s1, bus_stops s2 " +
                     "WHERE s1.bus_id = ? AND s2.bus_id = ? AND s1.stop_name = ? AND s2.stop_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, busId);
            ps.setInt(2, busId);
            ps.setString(3, origin);
            ps.setString(4, destination);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("distance");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ NEW: Get specific stop by name for a bus (used in MyBookingsPanel)
    public static BusStop getStopByName(int busId, String stopName) {
        String sql = "SELECT stop_id, bus_id, stop_name, stop_order, distance_from_last, distance_from_start, arrival_time " +
                     "FROM bus_stops WHERE bus_id = ? AND stop_name = ? LIMIT 1";
        BusStop stop = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, busId);
            ps.setString(2, stopName);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                stop = new BusStop();
                stop.setStopId(rs.getInt("stop_id"));
                stop.setBusId(rs.getInt("bus_id"));
                stop.setStopName(rs.getString("stop_name"));
                stop.setStopOrder(rs.getInt("stop_order"));
                stop.setDistanceFromLast(rs.getInt("distance_from_last"));
                stop.setDistanceFromStart(rs.getInt("distance_from_start"));

                Time sqlTime = rs.getTime("arrival_time");
                if (sqlTime != null) {
                    stop.setArrivalTime(sqlTime.toLocalTime().toString());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return stop;
    }
    
    public static boolean addBusStop(Long bus_id, BusStop bs) {
        String sql = "INSERT INTO bus_stops " +
                "(bus_id, stop_name, distance_from_start, departure_time, arrival_time, stop_order, distance_from_last) " +
                "VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, bus_id);
            ps.setString(2, bs.getStopName());
            ps.setInt(3, bs.getDistanceFromStart());
            ps.setString(4, bs.getDepartureTime() != null ? bs.getDepartureTime().toString() : "00:00");
            ps.setString(5, bs.getArrivalTime() != null ? bs.getArrivalTime().toString() : "00:00");
            ps.setInt(6, bs.getStopOrder());
            ps.setInt(7, bs.getDistanceFromLast());
            
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean deleteBusStops (Long bus_id) {
    	String sql = "DELETE FROM bus_stops where bus_id = ?"; 
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
               ps.setLong(1, bus_id);
               int count =  ps.executeUpdate();
               return count>-1;
           } catch (Exception e) {
               e.printStackTrace();
               return false;
           }
    }
}

