package model;

/**
 * Rentable — the core abstraction interface for any item that can be rented.
 *
 * Every vehicle type must implement this contract so that the service layer
 * can work with any Vehicle polymorphically without knowing its concrete type.
 *
 * This interface is a stand-alone rubric requirement distinct from the
 * abstract class Vehicle; it defines WHAT a rentable object must do,
 * while Vehicle defines HOW common behaviour is shared.
 */
public interface Rentable {

    /**
     * Calculates the total rental cost for the given number of days.
     * Each concrete Vehicle subclass provides its own pricing logic.
     *
     * @param days number of rental days (must be > 0)
     * @return total cost as a double
     */
    double calculateRent(int days);

    /**
     * Returns true when the vehicle is not currently rented out.
     */
    boolean isAvailable();

    /**
     * Marks the vehicle as rented (sets available = false).
     */
    void markAsRented();

    /**
     * Marks the vehicle as returned (sets available = true).
     */
    void markAsReturned();
}
