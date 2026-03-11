// Manager.java
public class Manager extends User {
    private String managerId; // Specific property only Managers have

    public Manager(String username, String password, String managerId) {
        super(username, password, "Manager");
        this.managerId = managerId;
    }

    public String getManagerId() { return managerId; }

    @Override
    public String toFileFormat() {
        return getUsername() + "," + getPassword() + "," + getRole() + "," + managerId;
    }
}