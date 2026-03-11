// Booking.java
// Represents a reservation made by a Customer for a specific Hall.
public class Booking {
    // OOP Concept: ENCAPSULATION
    private String bookingId;
    private String customerUsername; // Acts as a foreign key linking to the Customer
    private String hallId;           // Acts as a foreign key linking to the Hall
    private String bookingDate;
    private String startTime;
    private String endTime;
    private double totalPayment;
    private String status;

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

    public String getBookingId() { return bookingId; }
    public String getCustomerUsername() { return customerUsername; }
    public String getHallId() { return hallId; }
    public String getBookingDate() { return bookingDate; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public double getTotalPayment() { return totalPayment; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public String toFileFormat() {
        return bookingId + "," + customerUsername + "," + hallId + "," + bookingDate + "," +
                startTime + "," + endTime + "," + totalPayment + "," + status;
    }
}