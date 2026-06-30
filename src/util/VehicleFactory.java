package util;

import model.Bike;
import model.Car;
import model.Truck;
import model.Vehicle;

/**
 * VehicleFactory — centralizes object creation for Vehicle subclasses.
 *
 * Accepting a type string and returning the matching concrete subclass keeps
 * object-creation responsibility out of the DAO and service layers.
 * Any new vehicle type only requires adding one case here.
 */
public class VehicleFactory {

    /** Private constructor — this class is a pure static utility. */
    private VehicleFactory() {}

    /**
     * Creates and returns the correct Vehicle subclass based on the type string.
     *
     * @param type      "Car", "Bike", or "Truck" (case-insensitive)
     * @param id        database primary key (0 for unsaved objects)
     * @param name      vehicle display name
     * @param rate      daily rental rate
     * @param available initial availability flag
     * @return a Car, Bike, or Truck instance
     * @throws IllegalArgumentException for unrecognised type strings
     */
    public static Vehicle create(String type, int id, String name,
                                  double rate, boolean available) {
        if (type == null) {
            throw new IllegalArgumentException("Vehicle type cannot be null.");
        }
        switch (type.trim().toLowerCase()) {
            case "car":   return new Car(id, name, rate, available);
            case "bike":  return new Bike(id, name, rate, available);
            case "truck": return new Truck(id, name, rate, available);
            default:
                throw new IllegalArgumentException(
                    "Unknown vehicle type: \"" + type + "\". Use Car, Bike, or Truck.");
        }
    }
}
