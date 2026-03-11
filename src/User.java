// User.java
// This is an ABSTRACT base class representing a generic user in the system.
// OOP Concept: ABSTRACTION - We cannot create a direct "User" object, only its subclasses.
// OOP Concept: ENCAPSULATION - Data fields are private and protected, accessed only via methods.
public abstract class User {
    private String username;
    private String password;
    private String role; // Stores whether they are a Customer, Scheduler, etc.

    // Constructor: Initializes the basic user details
    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters and Setters for Encapsulation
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

    public String getRole() {
        return role;
    }

    // OOP Concept: POLYMORPHISM
    // An abstract method that forces all child classes (like Customer or Manager)
    // to define their own specific way of formatting data for text files.
    public abstract String toFileFormat();
}