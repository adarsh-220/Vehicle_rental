package dao;

import model.RentalRecord;
import model.Vehicle;
import util.VehicleFactory;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * VehicleDAO — Data Access Object containing ALL JDBC logic for the application.
 *
 * Provides full CRUD on the `vehicles` table plus rentVehicle / returnVehicle
 * state transitions. Uses PreparedStatements exclusively (never string-concatenated
 * SQL). Every method catches SQLException internally and surfaces a clean,
 * user-readable RuntimeException so callers never see a raw JDBC stack trace.
 *
 * The GUI must never call this class directly — it goes through RentalService.
 */
public class VehicleDAO {

    // ------------------------------------------------------------------ //
    //  CREATE                                                             //
    // ------------------------------------------------------------------ //

    /**
     * Inserts a new vehicle row and updates the Vehicle object with the
     * auto-generated primary key.
     *
     * @param vehicle the Vehicle to persist
     */
    public void addVehicle(Vehicle vehicle) {
        String sql = "INSERT INTO vehicles (name, type, rate_per_day, available) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, vehicle.getName());
            ps.setString(2, vehicle.getType());
            ps.setDouble(3, vehicle.getRatePerDay());
            ps.setBoolean(4, vehicle.isAvailable());
            ps.executeUpdate();

            // Retrieve and assign the auto-generated id back to the object.
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    vehicle.setId(keys.getInt(1));
                }
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to add vehicle: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  READ                                                               //
    // ------------------------------------------------------------------ //

    /**
     * Fetches all vehicles from the database and reconstructs the correct
     * concrete subclass through VehicleFactory.
     *
     * @return list of all vehicles (may be empty, never null)
     */
    public List<Vehicle> getAllVehicles() {
        String sql = "SELECT id, name, type, rate_per_day, available FROM vehicles ORDER BY id";
        List<Vehicle> vehicles = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                vehicles.add(mapRow(rs));
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to retrieve vehicles: " + e.getMessage(), e);
        }
        return vehicles;
    }

    /**
     * Fetches a single vehicle by its primary key.
     *
     * @param id the vehicle's database id
     * @return the Vehicle, or null if not found
     */
    public Vehicle getVehicleById(int id) {
        String sql = "SELECT id, name, type, rate_per_day, available FROM vehicles WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to fetch vehicle id=" + id + ": " + e.getMessage(), e);
        }
        return null;
    }

    // ------------------------------------------------------------------ //
    //  UPDATE                                                             //
    // ------------------------------------------------------------------ //

    /**
     * Updates the editable fields (name, rate_per_day) of an existing vehicle.
     * Availability is managed separately via rentVehicle / returnVehicle.
     *
     * @param vehicle Vehicle with updated name and ratePerDay
     */
    public void updateVehicle(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET name = ?, rate_per_day = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, vehicle.getName());
            ps.setDouble(2, vehicle.getRatePerDay());
            ps.setInt(3, vehicle.getId());
            ps.executeUpdate();

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to update vehicle: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  DELETE                                                             //
    // ------------------------------------------------------------------ //

    /**
     * Deletes a vehicle by id. Should only be called after confirming the
     * vehicle is not currently rented (business rule enforced by RentalService).
     *
     * @param id the vehicle's database id
     */
    public void deleteVehicle(int id) {
        String sql = "DELETE FROM vehicles WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to delete vehicle id=" + id + ": " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  STATE TRANSITIONS                                                  //
    // ------------------------------------------------------------------ //

    /**
     * Marks a vehicle as rented and creates a rental record in one transaction.
     *
     * @param record RentalRecord containing vehicle id, customer info, and cost
     */
    public void rentVehicle(RentalRecord record) {
        String updateVehicle = "UPDATE vehicles SET available = false WHERE id = ?";
        String insertRental  =
            "INSERT INTO rentals (vehicle_id, customer_name, days, total_amount, rent_date) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);   // treat both statements as one atomic transaction
            try (PreparedStatement psV = conn.prepareStatement(updateVehicle);
                 PreparedStatement psR = conn.prepareStatement(insertRental,
                                                Statement.RETURN_GENERATED_KEYS)) {

                psV.setInt(1, record.getVehicleId());
                psV.executeUpdate();

                psR.setInt(1,    record.getVehicleId());
                psR.setString(2, record.getCustomerName());
                psR.setInt(3,    record.getDays());
                psR.setDouble(4, record.getTotalAmount());
                psR.setDate(5,   Date.valueOf(record.getRentDate()));
                psR.executeUpdate();

                try (ResultSet keys = psR.getGeneratedKeys()) {
                    if (keys.next()) {
                        record.setRentalId(keys.getInt(1));
                    }
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to rent vehicle: " + e.getMessage(), e);
        }
    }

    /**
     * Marks a vehicle as returned and records the return date on the open rental.
     * Finds the most recent open rental for this vehicle.
     *
     * @param vehicleId the id of the vehicle being returned
     */
    public void returnVehicle(int vehicleId) {
        String updateVehicle = "UPDATE vehicles SET available = true WHERE id = ?";
        String updateRental  =
            "UPDATE rentals SET return_date = ? " +
            "WHERE vehicle_id = ? AND return_date IS NULL " +
            "ORDER BY rent_date DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);
            try (PreparedStatement psV = conn.prepareStatement(updateVehicle);
                 PreparedStatement psR = conn.prepareStatement(updateRental)) {

                psV.setInt(1, vehicleId);
                psV.executeUpdate();

                psR.setDate(1, Date.valueOf(LocalDate.now()));
                psR.setInt(2, vehicleId);
                psR.executeUpdate();

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to return vehicle: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  RENTAL HISTORY                                                     //
    // ------------------------------------------------------------------ //

    /**
     * Fetches the complete rental history joined with vehicle names,
     * ordered most-recent first.
     *
     * @return list of all RentalRecords
     */
    public List<RentalRecord> getAllRentals() {
        String sql =
            "SELECT r.id, r.vehicle_id, v.name, r.customer_name, " +
            "       r.days, r.total_amount, r.rent_date, r.return_date " +
            "FROM rentals r " +
            "JOIN vehicles v ON r.vehicle_id = v.id " +
            "ORDER BY r.rent_date DESC";

        List<RentalRecord> records = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Date returnDateRaw = rs.getDate("return_date");
                LocalDate returnDate = (returnDateRaw != null) ? returnDateRaw.toLocalDate() : null;

                records.add(new RentalRecord(
                    rs.getInt("id"),
                    rs.getInt("vehicle_id"),
                    rs.getString("name"),
                    rs.getString("customer_name"),
                    rs.getInt("days"),
                    rs.getDouble("total_amount"),
                    rs.getDate("rent_date").toLocalDate(),
                    returnDate
                ));
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to fetch rental history: " + e.getMessage(), e);
        }
        return records;
    }

    /**
     * Returns aggregate statistics used by the Dashboard: total vehicles,
     * available count, rented count, and total revenue.
     *
     * @return int[]{total, available, rented, revenue_as_int}   (revenue cast for display)
     */
    public double[] getDashboardStats() {
        String vehicleSql = "SELECT COUNT(*) AS total, SUM(available) AS avail FROM vehicles";
        String revenueSql = "SELECT COALESCE(SUM(total_amount), 0) AS revenue FROM rentals";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psV = conn.prepareStatement(vehicleSql);
             PreparedStatement psR = conn.prepareStatement(revenueSql);
             ResultSet rsV = psV.executeQuery();
             ResultSet rsR = psR.executeQuery()) {

            rsV.next();
            rsR.next();

            double total   = rsV.getDouble("total");
            double avail   = rsV.getDouble("avail");
            double revenue = rsR.getDouble("revenue");

            return new double[]{total, avail, total - avail, revenue};

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to fetch dashboard stats: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  PRIVATE HELPERS                                                    //
    // ------------------------------------------------------------------ //

    /**
     * Maps one ResultSet row to the correct concrete Vehicle subclass
     * using VehicleFactory so the DAO never needs to know about Car/Bike/Truck.
     */
    private Vehicle mapRow(ResultSet rs) throws SQLException {
        int     id        = rs.getInt("id");
        String  name      = rs.getString("name");
        String  type      = rs.getString("type");
        double  rate      = rs.getDouble("rate_per_day");
        boolean available = rs.getBoolean("available");
        return VehicleFactory.create(type, id, name, rate, available);
    }
}
