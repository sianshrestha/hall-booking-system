// Administrator.java
public class Administrator extends User {
    private String adminId;

    public Administrator(String username, String password, String adminId) {
        super(username, password, "Administrator");
        this.adminId = adminId;
    }

    public String getAdminId() { return adminId; }

    @Override
    public String toFileFormat() {
        return getUsername() + "," + getPassword() + "," + getRole() + "," + adminId;
    }
}