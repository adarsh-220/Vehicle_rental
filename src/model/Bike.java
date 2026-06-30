package model;

/**
 * Bike — concrete Vehicle subclass.
 *
 * Pricing logic: simple flat daily rate with no modifiers.
 * The straightforward formula contrasts with Car (discount) and
 * Truck (surcharge), making the polymorphic difference obvious.
 */
public class Bike extends Vehicle {

    public Bike(int id, String name, double ratePerDay, boolean available) {
        super(id, name, "Bike", ratePerDay, available);
    }

    public Bike(String name, double ratePerDay) {
        super(name, "Bike", ratePerDay);
    }

    /**
     * Calculates rental cost at a flat daily rate — no discounts or fees.
     *
     * @param days number of rental days
     * @return ratePerDay × days
     */
    @Override
    public double calculateRent(int days) {
        return getRatePerDay() * days;   // flat rate, no adjustments
    }
}
