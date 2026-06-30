package model;

/**
 * Truck — concrete Vehicle subclass.
 *
 * Pricing logic: daily rate multiplied by days PLUS a flat ₹500 handling
 * and insurance surcharge added unconditionally. This fixed overhead is what
 * distinguishes Truck pricing from Car (discount) and Bike (flat rate).
 */
public class Truck extends Vehicle {

    /** Fixed overhead charged on every Truck rental regardless of duration. */
    private static final double HANDLING_FEE = 500.0;

    public Truck(int id, String name, double ratePerDay, boolean available) {
        super(id, name, "Truck", ratePerDay, available);
    }

    public Truck(String name, double ratePerDay) {
        super(name, "Truck", ratePerDay);
    }

    /**
     * Calculates rental cost as daily rate × days, plus the flat handling fee.
     *
     * @param days number of rental days
     * @return (ratePerDay × days) + HANDLING_FEE
     */
    @Override
    public double calculateRent(int days) {
        return (getRatePerDay() * days) + HANDLING_FEE;   // surcharge always added
    }
}
