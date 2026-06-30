package model;

/**
 * Car — concrete Vehicle subclass.
 *
 * Pricing logic: standard daily rate for the first 6 days;
 * a 10 % loyalty discount applies when renting for 7 or more days.
 * This distinct rule demonstrates polymorphism vs Bike and Truck.
 */
public class Car extends Vehicle {

    /** Minimum days to qualify for the long-rental discount. */
    private static final int    DISCOUNT_THRESHOLD = 7;
    /** Discount factor applied when threshold is met (10 % off). */
    private static final double DISCOUNT_FACTOR    = 0.90;

    public Car(int id, String name, double ratePerDay, boolean available) {
        super(id, name, "Car", ratePerDay, available);
    }

    public Car(String name, double ratePerDay) {
        super(name, "Car", ratePerDay);
    }

    /**
     * Calculates rental cost with an optional long-stay discount.
     *
     * @param days number of rental days
     * @return total cost (discounted if days >= DISCOUNT_THRESHOLD)
     */
    @Override
    public double calculateRent(int days) {
        double base = getRatePerDay() * days;
        if (days >= DISCOUNT_THRESHOLD) {
            return base * DISCOUNT_FACTOR;   // 10 % off for weekly+ rentals
        }
        return base;
    }
}
