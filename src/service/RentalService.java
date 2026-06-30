package service;

import dao.VehicleDAO;
import model.RentalRecord;
import model.Vehicle;
import util.VehicleFactory;

import java.util.List;

/**
 * RentalService — the business-logic layer sitting between the GUI and the DAO.
 *
 * Enforces all business rules and throws RentalException for any violation so
 * that the GUI only has to catch one well-defined exception type and display
 * its message. The GUI never calls VehicleDAO directly.
 *
 * Responsibilities:
 *   - Input validation (empty names, non-positive rates/days)
 *   - Availability checks (can't rent a rented vehicle, can't return an available one)
 *   - Delegation to VehicleDAO for persistence
 *   - Polymorphic rent calculation via vehicle.calculateRent(days)
 */
public class RentalService {

    private final VehicleDAO dao;

    public RentalService() {
        this.dao = new VehicleDAO();
    }

    // ------------------------------------------------------------------ //
    //  Vehicle management                                                 //
    // ------------------------------------------------------------------ //

    /**
     * Validates and persists a new vehicle.
     *
     * @param name       vehicle name (non-empty)
     * @param type       one of Car / Bike / Truck
     * @param ratePerDay daily rental rate (must be > 0)
     * @throws RentalException if validation fails or the DAO throws
     */
    public void addVehicle(String name, String type, double ratePerDay) throws RentalException {
        validateName(name, "Vehicle name");
        validateRate(ratePerDay);

        try {
            Vehicle v = VehicleFactory.create(type, 0, name.trim(), ratePerDay, true);
            dao.addVehicle(v);
        } catch (RuntimeException e) {
            throw new RentalException("Could not add vehicle: " + e.getMessage(), e);
        }
    }

    /**
     * Validates and updates an existing vehicle's name and rate.
     *
     * @param id         vehicle id (must exist)
     * @param name       new name (non-empty)
     * @param ratePerDay new rate (must be > 0)
     * @throws RentalException if validation fails, vehicle not found, or DAO throws
     */
    public void updateVehicle(int id, String name, double ratePerDay) throws RentalException {
        validateName(name, "Vehicle name");
        validateRate(ratePerDay);

        try {
            Vehicle v = dao.getVehicleById(id);
            if (v == null) {
                throw new RentalException("Vehicle not found (id=" + id + ").");
            }
            v.setName(name.trim());
            v.setRatePerDay(ratePerDay);
            dao.updateVehicle(v);
        } catch (RentalException re) {
            throw re;
        } catch (RuntimeException e) {
            throw new RentalException("Could not update vehicle: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a vehicle after confirming it is not currently rented.
     *
     * @param id vehicle id to delete
     * @throws RentalException if the vehicle is rented or does not exist
     */
    public void deleteVehicle(int id) throws RentalException {
        try {
            Vehicle v = dao.getVehicleById(id);
            if (v == null) {
                throw new RentalException("Vehicle not found (id=" + id + ").");
            }
            if (!v.isAvailable()) {
                throw new RentalException(
                    "Cannot delete \"" + v.getName() + "\" — it is currently rented out.");
            }
            dao.deleteVehicle(id);
        } catch (RentalException re) {
            throw re;
        } catch (RuntimeException e) {
            throw new RentalException("Could not delete vehicle: " + e.getMessage(), e);
        }
    }

    /** Returns all vehicles from the DAO. */
    public List<Vehicle> getAllVehicles() throws RentalException {
        try {
            return dao.getAllVehicles();
        } catch (RuntimeException e) {
            throw new RentalException("Could not load vehicles: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  Rental operations                                                  //
    // ------------------------------------------------------------------ //

    /**
     * Rents a vehicle to a customer.
     * Validates inputs, checks availability, calculates cost polymorphically,
     * then delegates to the DAO.
     *
     * @param vehicleId    database id of the vehicle
     * @param customerName non-empty customer name
     * @param days         number of days (must be > 0)
     * @return the completed RentalRecord (with generated id and calculated cost)
     * @throws RentalException if any validation or business rule fails
     */
    public RentalRecord rentVehicle(int vehicleId, String customerName, int days)
            throws RentalException {

        validateName(customerName, "Customer name");
        validateDays(days);

        try {
            Vehicle v = dao.getVehicleById(vehicleId);
            if (v == null) {
                throw new RentalException("Vehicle not found (id=" + vehicleId + ").");
            }
            if (!v.isAvailable()) {
                throw new RentalException(
                    "\"" + v.getName() + "\" is already rented out.");
            }

            // Polymorphic cost calculation — works for Car, Bike, or Truck
            double cost = v.calculateRent(days);
            RentalRecord record = new RentalRecord(vehicleId, v.getName(),
                                                   customerName.trim(), days, cost);
            dao.rentVehicle(record);
            return record;

        } catch (RentalException re) {
            throw re;
        } catch (RuntimeException e) {
            throw new RentalException("Could not process rental: " + e.getMessage(), e);
        }
    }

    /**
     * Returns a rented vehicle.
     * Confirms the vehicle exists and is actually rented before delegating.
     *
     * @param vehicleId database id of the vehicle to return
     * @throws RentalException if the vehicle is already available or not found
     */
    public void returnVehicle(int vehicleId) throws RentalException {
        try {
            Vehicle v = dao.getVehicleById(vehicleId);
            if (v == null) {
                throw new RentalException("Vehicle not found (id=" + vehicleId + ").");
            }
            if (v.isAvailable()) {
                throw new RentalException(
                    "\"" + v.getName() + "\" is not currently rented.");
            }
            dao.returnVehicle(vehicleId);
        } catch (RentalException re) {
            throw re;
        } catch (RuntimeException e) {
            throw new RentalException("Could not process return: " + e.getMessage(), e);
        }
    }

    /** Returns complete rental history for the History panel. */
    public List<RentalRecord> getAllRentals() throws RentalException {
        try {
            return dao.getAllRentals();
        } catch (RuntimeException e) {
            throw new RentalException("Could not load rental history: " + e.getMessage(), e);
        }
    }

    /** Returns dashboard statistics array: [total, available, rented, revenue]. */
    public double[] getDashboardStats() throws RentalException {
        try {
            return dao.getDashboardStats();
        } catch (RuntimeException e) {
            throw new RentalException("Could not load dashboard stats: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  Private validation helpers                                         //
    // ------------------------------------------------------------------ //

    /** Throws RentalException if the string is null or blank. */
    private void validateName(String value, String fieldLabel) throws RentalException {
        if (value == null || value.trim().isEmpty()) {
            throw new RentalException(fieldLabel + " cannot be empty.");
        }
    }

    /** Throws RentalException if rate is not a positive number. */
    private void validateRate(double rate) throws RentalException {
        if (rate <= 0) {
            throw new RentalException("Rate per day must be a positive number.");
        }
    }

    /** Throws RentalException if days is not a positive integer. */
    private void validateDays(int days) throws RentalException {
        if (days <= 0) {
            throw new RentalException("Number of days must be greater than zero.");
        }
    }
}
