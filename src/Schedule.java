// Schedule.java
// Represents a block of time where a hall is either available or under maintenance.
public class Schedule {
    private String hallId;
    private String scheduleType;
    private String startDate;
    private String startTime;
    private String endDate;
    private String endTime;
    private String remarks;

    public Schedule(String hallId, String scheduleType, String startDate, String startTime,
                    String endDate, String endTime, String remarks) {
        this.hallId = hallId;
        this.scheduleType = scheduleType;
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
        // Data sanitization: Prevent null remarks from breaking our CSV file structure
        this.remarks = (remarks == null || remarks.trim().isEmpty()) ? "None" : remarks;
    }

    public String toFileFormat() {
        return hallId + "," + scheduleType + "," + startDate + "," + startTime + "," +
                endDate + "," + endTime + "," + remarks;
    }
}