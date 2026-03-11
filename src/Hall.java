// Hall.java
// This class acts as a blueprint for creating Hall objects in our system.
public class Hall {
    // OOP Concept: ENCAPSULATION - We restrict direct access to these fields.
    // This prevents other parts of the program from accidentally changing a hall's ID or capacity.
    private String hallId;
    private String hallType;
    private int capacity;
    private double pricePerHour;
    private String maintenanceStatus;

    // Constructor to initialize a new Hall object
    public Hall(String hallId, String hallType, int capacity, double pricePerHour, String maintenanceStatus) {
        this.hallId = hallId;
        this.hallType = hallType;
        this.capacity = capacity;
        this.pricePerHour = pricePerHour;
        this.maintenanceStatus = maintenanceStatus;
    }

    // Getters to safely read the encapsulated data
    public String getHallId() { return hallId; }
    public String getHallType() { return hallType; }
    public int getCapacity() { return capacity; }
    public double getPricePerHour() { return pricePerHour; }
    public String getMaintenanceStatus() { return maintenanceStatus; }

    // Setters allow controlled modification of specific fields (like updating status)
    public void setMaintenanceStatus(String maintenanceStatus) { this.maintenanceStatus = maintenanceStatus; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }

    // Prepares the object's data to be saved as a single line in a comma-separated text file.
    public String toFileFormat() {
        return hallId + "," + hallType + "," + capacity + "," + pricePerHour + "," + maintenanceStatus;
    }
}