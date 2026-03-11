// Issue.java
// Represents a maintenance problem reported by a Customer.
public class Issue {
    private String issueId;
    private String customerUsername;
    private String hallId;
    private String description;
    private String assignedScheduler;
    private String status;

    public Issue(String issueId, String customerUsername, String hallId, String description, String assignedScheduler, String status) {
        this.issueId = issueId;
        this.customerUsername = customerUsername;
        this.hallId = hallId;
        this.description = description;
        this.assignedScheduler = assignedScheduler;
        this.status = status;
    }

    public String toFileFormat() {
        return issueId + "," + customerUsername + "," + hallId + "," + description + "," + assignedScheduler + "," + status;
    }
}