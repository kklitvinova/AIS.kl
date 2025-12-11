package lt.viko.ais.domain;

/**
 * Base User class demonstrating OOP principles:
 * - Encapsulation: private fields with getters/setters
 * - Polymorphism: showInformation() method can be overridden
 * - Abstraction: serves as base for Admin, Teacher, Student
 */
public class User {
    private int id;
    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private Role role;

    public User() {}

    public User(int id, String firstName, String lastName, String username, String password, Role role) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Polymorphic method - can be overridden by subclasses
    public String showInformation() {
        return String.format("User: %s %s (Role: %s)", firstName, lastName, role);
    }

    // Getters and Setters (Encapsulation)
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }
    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return showInformation();
    }
}