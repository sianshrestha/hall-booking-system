// Hall.java
public class Hall {
    private String hallId;
    private String hallType;
    private int capacity;
    private double pricePerHour;
    private String maintenanceStatus; // e.g., "Available", "Under Maintenance"

    // Constructor
    public Hall(String hallId, String hallType, int capacity, double pricePerHour, String maintenanceStatus) {
        this.hallId = hallId;
        this.hallType = hallType;
        this.capacity = capacity;
        this.pricePerHour = pricePerHour;
        this.maintenanceStatus = maintenanceStatus;
    }

    // Getters
    public String getHallId() { return hallId; }
    public String getHallType() { return hallType; }
    public int getCapacity() { return capacity; }
    public double getPricePerHour() { return pricePerHour; }
    public String getMaintenanceStatus() { return maintenanceStatus; }

    // Setters
    public void setMaintenanceStatus(String maintenanceStatus) { this.maintenanceStatus = maintenanceStatus; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }

    // Formats the object for text file storage
    public String toFileFormat() {
        return hallId + "," + hallType + "," + capacity + "," + pricePerHour + "," + maintenanceStatus;
    }
}