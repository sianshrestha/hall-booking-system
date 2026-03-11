// Scheduler.java
public class Scheduler extends User {
    private String staffId;

    public Scheduler(String username, String password, String staffId) {
        super(username, password, "Scheduler");
        this.staffId = staffId;
    }

    public String getStaffId() { return staffId; }

    @Override
    public String toFileFormat() {
        return getUsername() + "," + getPassword() + "," + getRole() + "," + staffId;
    }
}
