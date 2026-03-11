// Booking.java
public class Booking {
    private String bookingId;
    private String customerUsername;
    private String hallId;
    private String bookingDate; // Format: YYYY-MM-DD
    private String startTime;
    private String endTime;
    private double totalPayment;
    private String status; // "Upcoming", "Past", "Cancelled"

    // Constructor
    public Booking(String bookingId, String customerUsername, String hallId, String bookingDate,
                   String startTime, String endTime, double totalPayment, String status) {
        this.bookingId = bookingId;
        this.customerUsername = customerUsername;
        this.hallId = hallId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalPayment = totalPayment;
        this.status = status;
    }

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public String getCustomerUsername() { return customerUsername; }
    public String getHallId() { return hallId; }
    public String getBookingDate() { return bookingDate; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public double getTotalPayment() { return totalPayment; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    // Formats the object for text file storage
    public String toFileFormat() {
        return bookingId + "," + customerUsername + "," + hallId + "," + bookingDate + "," +
                startTime + "," + endTime + "," + totalPayment + "," + status;
    }
}