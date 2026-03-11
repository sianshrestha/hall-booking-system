// Scheduler.java
public class Scheduler extends User {
    private String staffId; // Specific property only Schedulers have

    public Scheduler(String username, String password, String staffId) {
        super(username, password, "Scheduler"); // Passes data to parent User class
        this.staffId = staffId;
    }

    public String getStaffId() { return staffId; }

    @Override
    public String toFileFormat() {
        return getUsername() + "," + getPassword() + "," + getRole() + "," + staffId;
    }
}