package model;

/**
 * Vehicle — abstract base class that implements the Rentable interface.
 *
 * Encapsulates the common state all vehicles share (id, name, type,
 * ratePerDay, available). Concrete subclasses (Car, Bike, Truck) must
 * implement calculateRent() with their own pricing logic, satisfying
 * the polymorphism requirement.
 *
 * All fields are private and exposed only through getters/setters
 * to enforce encapsulation.
 */
public abstract class Vehicle implements Rentable {

    // --- Encapsulated fields ---
    private int    id;
    private String name;
    private String type;
    private double ratePerDay;
    private boolean available;

    /**
     * Full constructor used by VehicleFactory and VehicleDAO when
     * reconstructing a vehicle from the database.
     */
    public Vehicle(int id, String name, String type, double ratePerDay, boolean available) {
        this.id         = id;
        this.name       = name;
        this.type       = type;
        this.ratePerDay = ratePerDay;
        this.available  = available;
    }

    /**
     * Convenience constructor for creating a new vehicle before it has
     * been assigned a database ID (id defaults to 0).
     */
    public Vehicle(String name, String type, double ratePerDay) {
        this(0, name, type, ratePerDay, true);
    }

    // ------------------------------------------------------------------ //
    //  Rentable interface — state-change methods shared by all vehicles   //
    // ------------------------------------------------------------------ //

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void markAsRented() {
        this.available = false;
    }

    @Override
    public void markAsReturned() {
        this.available = true;
    }

    /**
     * calculateRent() is intentionally left abstract so each subclass
     * can apply its own pricing formula — this is the polymorphism hook.
     */
    @Override
    public abstract double calculateRent(int days);

    // ------------------------------------------------------------------ //
    //  Getters and Setters (encapsulation)                                //
    // ------------------------------------------------------------------ //

    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }

    public String getName()              { return name; }
    public void setName(String name)     { this.name = name; }

    public String getType()              { return type; }
    public void setType(String type)     { this.type = type; }

    public double getRatePerDay()             { return ratePerDay; }
    public void setRatePerDay(double rate)    { this.ratePerDay = rate; }

    public void setAvailable(boolean available) { this.available = available; }

    /**
     * Human-readable summary — useful for debugging and log messages.
     */
    @Override
    public String toString() {
        return String.format("%s [%s] id=%d rate=%.2f available=%b",
                name, type, id, ratePerDay, available);
    }
}
