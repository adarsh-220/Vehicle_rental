package model;

import java.time.LocalDate;

/**
 * RentalRecord — POJO representing one completed or active rental transaction.
 *
 * Stored in the `rentals` table and displayed in the History tab.
 * All fields are private; public getters/setters enforce encapsulation.
 */
public class RentalRecord {

    private int        rentalId;
    private int        vehicleId;
    private String     vehicleName;
    private String     customerName;
    private int        days;
    private double     totalAmount;
    private LocalDate  rentDate;
    private LocalDate  returnDate;   // null while the rental is still active

    /**
     * Full constructor used when reading a record from the database.
     */
    public RentalRecord(int rentalId, int vehicleId, String vehicleName,
                        String customerName, int days, double totalAmount,
                        LocalDate rentDate, LocalDate returnDate) {
        this.rentalId     = rentalId;
        this.vehicleId    = vehicleId;
        this.vehicleName  = vehicleName;
        this.customerName = customerName;
        this.days         = days;
        this.totalAmount  = totalAmount;
        this.rentDate     = rentDate;
        this.returnDate   = returnDate;
    }

    /**
     * Constructor for creating a new rental record before it has a DB id.
     * returnDate starts null (will be set when the vehicle is returned).
     */
    public RentalRecord(int vehicleId, String vehicleName,
                        String customerName, int days, double totalAmount) {
        this(0, vehicleId, vehicleName, customerName, days, totalAmount,
             LocalDate.now(), null);
    }

    // ------------------------------------------------------------------ //
    //  Getters and Setters                                                //
    // ------------------------------------------------------------------ //

    public int       getRentalId()                           { return rentalId; }
    public void      setRentalId(int rentalId)               { this.rentalId = rentalId; }

    public int       getVehicleId()                          { return vehicleId; }
    public void      setVehicleId(int vehicleId)             { this.vehicleId = vehicleId; }

    public String    getVehicleName()                        { return vehicleName; }
    public void      setVehicleName(String vehicleName)      { this.vehicleName = vehicleName; }

    public String    getCustomerName()                       { return customerName; }
    public void      setCustomerName(String customerName)    { this.customerName = customerName; }

    public int       getDays()                               { return days; }
    public void      setDays(int days)                       { this.days = days; }

    public double    getTotalAmount()                        { return totalAmount; }
    public void      setTotalAmount(double totalAmount)      { this.totalAmount = totalAmount; }

    public LocalDate getRentDate()                           { return rentDate; }
    public void      setRentDate(LocalDate rentDate)         { this.rentDate = rentDate; }

    public LocalDate getReturnDate()                         { return returnDate; }
    public void      setReturnDate(LocalDate returnDate)     { this.returnDate = returnDate; }
}
