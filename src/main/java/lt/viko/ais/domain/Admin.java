package lt.viko.ais.domain;

/**
 * Admin class demonstrating:
 * - Inheritance: extends User
 * - Polymorphism: overrides showInformation()
 */
public class Admin extends User {

    public Admin(int id, String firstName, String lastName, String username, String password) {
        super(id, firstName, lastName, username, password, Role.ADMIN);
    }

    /**
     * Polymorphic method override
     * Demonstrates different behavior for Admin role
     */
    @Override
    public String showInformation() {
        return "👤 Administrator: " + getFirstName() + " " + getLastName() +
                " | Access: Full System Control";
    }

    @Override
    public String toString() {
        return "Administrator: " + getFirstName() + " " + getLastName();
    }
}