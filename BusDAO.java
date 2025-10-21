package dao;

import model.Bus;
import model.Stop;
import  dao.BusStopDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusDAO {

	/**
	 * Retrieve all buses from the database.
	 */
	public static List<Bus> getAllBuses() {
		List<Bus> buses = new ArrayList<>();
		String sql = "SELECT * FROM buses";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				Bus b = new Bus();
				b.setBusId(rs.getInt("busId"));
				b.setBusName(rs.getString("busName"));
				b.setBusType(rs.getString("busType"));
				b.setSeats(rs.getInt("seats"));
				b.setOrigin(rs.getString("origin"));
				b.setDestination(rs.getString("destination"));

				String departure = rs.getString("departure_time");
				String arrival = rs.getString("arrival_time");

				// If missing, fetch from bus_stops table (using BusStopDAO)
				if ((departure == null || departure.isEmpty()) || (arrival == null || arrival.isEmpty())) {

					List<Stop> stops = getStopsForBus(rs.getInt("busId"));
					if (!stops.isEmpty()) {
						if (departure == null || departure.isEmpty()) {
							departure = stops.get(0).getDepartureTime(); // first stop departure
							b.setOrigin(stops.get(0).getStopName()); // update origin
						}
						if (arrival == null || arrival.isEmpty()) {
							Stop lastStop = stops.get(stops.size() - 1);
							arrival = lastStop.getArrivalTime(); // last stop arrival
							b.setDestination(lastStop.getStopName()); // update destination
						}
					}
				}

				b.setDepartureTime(departure);
				b.setArrivalTime(arrival);

				b.setRoute(rs.getString("route"));
				b.setFarePerKm(rs.getDouble("fare_per_km"));
				b.setTotalDistance(rs.getInt("total_distance"));
				b.setStops(rs.getString("stops"));

				buses.add(b);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return buses;
	}

	/**
	 * Insert a new bus into the database.
	 */
	public static long addBus(Bus bus) {
		String sql = "INSERT INTO buses "
				+ "(busName, busType, seats, origin, destination, departure_time, arrival_time, route, fare_per_km, total_distance, stops) "
				+ "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, bus.getBusName());
			ps.setString(2, bus.getBusType());
			ps.setInt(3, bus.getSeats());
			ps.setString(4, bus.getOrigin());
			ps.setString(5, bus.getDestination());
			ps.setString(6, bus.getDepartureTime());
			ps.setString(7, bus.getArrivalTime());
			ps.setString(8, bus.getRoute());
			ps.setDouble(9, bus.getFarePerKm());
			ps.setInt(10, bus.getTotalDistance());
			ps.setString(11, bus.getStops());

			if (ps.executeUpdate() > 0) {
				ResultSet rs = ps.getGeneratedKeys();
				if (rs.next()) {
					long newId = rs.getLong(1);
					return newId;
				}
			}
			return -1;
		} catch (Exception e) {
			e.printStackTrace();
			return -1;
		}
	}

	/**
	 * Update an existing bus by ID.
	 */
	public static long updateBus(Bus bus) {
		String sql = "UPDATE buses SET "
				+ "busName=?, busType=?, seats=?, origin=?, destination=?, departure_time=?, arrival_time=?, "
				+ "route=?, fare_per_km=?, total_distance=?, stops=? WHERE busId=?";
		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, bus.getBusName());
			ps.setString(2, bus.getBusType());
			ps.setInt(3, bus.getSeats());
			ps.setString(4, bus.getOrigin());
			ps.setString(5, bus.getDestination());
			ps.setString(6, bus.getDepartureTime());
			ps.setString(7, bus.getArrivalTime());
			ps.setString(8, bus.getRoute());
			ps.setDouble(9, bus.getFarePerKm());
			ps.setInt(10, bus.getTotalDistance());
			ps.setString(11, bus.getStops());
			ps.setInt(12, bus.getBusId());

			if (ps.executeUpdate() > 0) {
				return bus.getBusId();
			}
			return -1;
		} catch (Exception e) {
			e.printStackTrace();
			return -1;
		}
	}

	/**
	 * Delete a bus by its ID.
	 */
	public static boolean deleteBus(Long busId) {
		String sql = "DELETE FROM buses WHERE busId=?";
		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			BusStopDAO.deleteBusStops(busId);
			ps.setLong(1, busId);
			return ps.executeUpdate() > 0;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Fetch a single bus by its ID.
	 */
	public static Bus getBusById(int busId) {
		String sql = "SELECT * FROM buses WHERE busId=?";
		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, busId);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				Bus b = new Bus();
				b.setBusId(rs.getInt("busId"));
				b.setBusName(rs.getString("busName"));
				b.setBusType(rs.getString("busType"));
				b.setSeats(rs.getInt("seats"));
				b.setOrigin(rs.getString("origin"));
				b.setDestination(rs.getString("destination"));

				String departure = rs.getString("departure_time");
				String arrival = rs.getString("arrival_time");

				if ((departure == null || departure.isEmpty()) || (arrival == null || arrival.isEmpty())) {
					List<Stop> stops = getStopsForBus(busId);
					if (!stops.isEmpty()) {
						if (departure == null || departure.isEmpty()) {
							departure = stops.get(0).getDepartureTime();
							b.setOrigin(stops.get(0).getStopName());
						}
						if (arrival == null || arrival.isEmpty()) {
							Stop lastStop = stops.get(stops.size() - 1);
							arrival = lastStop.getArrivalTime();
							b.setDestination(lastStop.getStopName());
						}
					}
				}

				b.setDepartureTime(departure);
				b.setArrivalTime(arrival);
				b.setRoute(rs.getString("route"));
				b.setFarePerKm(rs.getDouble("fare_per_km"));
				b.setTotalDistance(rs.getInt("total_distance"));
				b.setStops(rs.getString("stops"));
				return b;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * Fetch all stops for a given bus from the bus_stops table. Updated to use
	 * bus_stops instead of stops table.
	 */
	public static List<Stop> getStopsForBus(int busId) {
		List<Stop> stops = new ArrayList<>();
		// Changed from 'stops' table to 'bus_stops' table
		String sql = "SELECT stop_name, arrival_time, distance_from_start "
				+ "FROM bus_stops WHERE bus_id = ? ORDER BY stop_order ASC";
		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, busId);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Stop s = new Stop();
				s.setStopName(rs.getString("stop_name"));

				// bus_stops stores TIME type, convert to String format
				Time arrivalTime = rs.getTime("arrival_time");
				if (arrivalTime != null) {
					s.setArrivalTime(arrivalTime.toString()); // Converts to HH:mm:ss format
					// Use same time for departure since bus_stops doesn't have separate
					// departure_time
					s.setDepartureTime(arrivalTime.toString());
				} else {
					s.setArrivalTime("00:00:00");
					s.setDepartureTime("00:00:00");
				}

				s.setDistanceFromStart(rs.getInt("distance_from_start"));
				stops.add(s);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return stops;
	}
}