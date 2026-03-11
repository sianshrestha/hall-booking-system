// Customer.java
// OOP Concept: INHERITANCE - The 'extends' keyword means Customer inherits all properties
// and methods (like username and password) from the abstract User class.
public class Customer extends User {
    // OOP Concept: ENCAPSULATION - These properties are private to the Customer.
    private String email;
    private String phoneNumber;

    // Constructor
    public Customer(String username, String password, String email, String phoneNumber) {
        // OOP Concept: INHERITANCE - 'super()' calls the constructor of the Parent (User) class
        // to handle the username, password, and role setup.
        super(username, password, "Customer");
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    // OOP Concept: POLYMORPHISM - We use @Override to provide the Customer's specific
    // implementation of the abstract toFileFormat() method defined in the User class.
    @Override
    public String toFileFormat() {
        return getUsername() + "," + getPassword() + "," + getRole() + "," + email + "," + phoneNumber;
    }
}