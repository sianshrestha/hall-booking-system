// Schedule.java
public class Schedule {
    private String hallId;
    private String scheduleType; // "Availability" or "Maintenance"
    private String startDate;    // e.g., YYYY-MM-DD
    private String startTime;    // e.g., HH:MM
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
        // If remarks are empty, we save a space to prevent array splitting errors later
        this.remarks = (remarks == null || remarks.trim().isEmpty()) ? "None" : remarks;
    }

    // Formats the object for text file storage
    public String toFileFormat() {
        return hallId + "," + scheduleType + "," + startDate + "," + startTime + "," +
                endDate + "," + endTime + "," + remarks;
    }
}