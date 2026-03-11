// Customer.java
public class Customer extends User {
    private String email;
    private String phoneNumber;

    // Constructor
    public Customer(String username, String password, String email, String phoneNumber) {
        super(username, password, "Customer");
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    // Formats the object into a comma-separated string for text file storage
    @Override
    public String toFileFormat() {
        return getUsername() + "," + getPassword() + "," + getRole() + "," + email + "," + phoneNumber;
    }
}