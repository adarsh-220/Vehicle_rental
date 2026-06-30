package service;

/**
 * RentalException — custom checked exception for business-rule violations.
 *
 * Thrown by RentalService when a requested operation cannot proceed
 * (e.g., renting an already-rented vehicle, non-positive days, empty name).
 * The GUI catches this and displays its message cleanly without showing
 * a stack trace to the user.
 *
 * Being a checked exception forces every caller to acknowledge it explicitly,
 * making the error-handling intention visible at the API boundary.
 */
public class RentalException extends Exception {

    /**
     * Constructs a RentalException with a user-readable message.
     *
     * @param message description of the violated business rule
     */
    public RentalException(String message) {
        super(message);
    }

    /**
     * Constructs a RentalException wrapping a lower-level cause,
     * used when a DAO RuntimeException needs to be re-surfaced through
     * the service layer with additional context.
     *
     * @param message description of the violated business rule
     * @param cause   the underlying exception
     */
    public RentalException(String message, Throwable cause) {
        super(message, cause);
    }
}
