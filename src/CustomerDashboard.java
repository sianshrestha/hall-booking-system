import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class CustomerDashboard extends JFrame {
    private String username;

    // UI Elements for Booking
    private JTable availableHallsTable;
    private DefaultTableModel hallsTableModel;
    private JTextField txtDate, txtStartTime, txtEndTime, txtDuration;

    // UI Elements for My Bookings
    private JTable myBookingsTable;
    private DefaultTableModel bookingsTableModel;

    public CustomerDashboard(String username) {
        this.username = username;
        setTitle("Customer Dashboard - Welcome, " + username);
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Book a Hall", createBookingPanel());
        tabbedPane.addTab("My Bookings", createMyBookingsPanel());

        tabbedPane.addTab("Report Issue", createReportIssuePanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Top Panel for Logout
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        topPanel.add(btnLogout);
        add(topPanel, BorderLayout.NORTH);
    }

    // ==========================================
    // TAB 1: BOOK A HALL
    // ==========================================
    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Center: Table of Available Halls
        String[] columns = {"Hall ID", "Type", "Capacity", "Price/Hr"};
        hallsTableModel = new DefaultTableModel(columns, 0);
        availableHallsTable = new JTable(hallsTableModel);
        panel.add(new JScrollPane(availableHallsTable), BorderLayout.CENTER);
        loadAvailableHalls();

        // Bottom: Booking Form
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Enter Booking Details"));

        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        txtDate = new JTextField();
        formPanel.add(txtDate);

        formPanel.add(new JLabel("Start Time (HH:MM):"));
        txtStartTime = new JTextField();
        formPanel.add(txtStartTime);

        formPanel.add(new JLabel("End Time (HH:MM):"));
        txtEndTime = new JTextField();
        formPanel.add(txtEndTime);

        formPanel.add(new JLabel("Duration (Hours):"));
        txtDuration = new JTextField();
        formPanel.add(txtDuration);

        JButton btnBook = new JButton("Book & Pay");
        formPanel.add(btnBook);
        formPanel.add(new JLabel("")); // Spacer

        panel.add(formPanel, BorderLayout.SOUTH);

        btnBook.addActionListener(e -> processBooking());

        return panel;
    }

    private void loadAvailableHalls() {
        hallsTableModel.setRowCount(0);
        List<String> halls = FileHandler.readFromFile("halls.txt");
        for (String line : halls) {
            String[] data = line.split(",");
            // Check if status is "Available"
            if (data.length == 5 && data[4].equalsIgnoreCase("Available")) {
                hallsTableModel.addRow(new String[]{data[0], data[1], data[2], data[3]});
            }
        }
    }

    private void processBooking() {
        int selectedRow = availableHallsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a hall from the table to book.");
            return;
        }

        String hallId = availableHallsTable.getValueAt(selectedRow, 0).toString();
        double pricePerHour = Double.parseDouble(availableHallsTable.getValueAt(selectedRow, 3).toString());

        String date = txtDate.getText();
        String startTime = txtStartTime.getText();
        String endTime = txtEndTime.getText();
        String durationStr = txtDuration.getText();

        if (date.isEmpty() || startTime.isEmpty() || endTime.isEmpty() || durationStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all details.");
            return;
        }

        try {
            // Validate date format
            LocalDate.parse(date);
            double hours = Double.parseDouble(durationStr);
            double totalPayment = pricePerHour * hours;
            String bookingId = "BKG-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();

            // Show Receipt
            String receiptMessage = "--- PAYMENT RECEIPT ---\n" +
                    "Booking ID: " + bookingId + "\n" +
                    "Hall ID: " + hallId + "\n" +
                    "Date: " + date + " | " + startTime + " to " + endTime + "\n" +
                    "Total Paid: RM " + totalPayment + "\n" +
                    "-----------------------\n" +
                    "Payment Successful!";
            JOptionPane.showMessageDialog(this, receiptMessage, "Payment Receipt", JOptionPane.INFORMATION_MESSAGE);

            // Save to bookings.txt
            Booking newBooking = new Booking(bookingId, username, hallId, date, startTime, endTime, totalPayment, "Upcoming");
            FileHandler.writeToFile("bookings.txt", newBooking.toFileFormat());

            // Clear inputs & refresh bookings table
            txtDate.setText(""); txtStartTime.setText(""); txtEndTime.setText(""); txtDuration.setText("");
            loadMyBookings();

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date format! Please use YYYY-MM-DD.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Duration must be a number.");
        }
    }

    // ==========================================
    // TAB 2: MY BOOKINGS (With Cancellation)
    // ==========================================
    private JPanel createMyBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Booking ID", "Hall ID", "Date", "Start", "End", "Total (RM)", "Status"};
        bookingsTableModel = new DefaultTableModel(columns, 0);
        myBookingsTable = new JTable(bookingsTableModel);
        panel.add(new JScrollPane(myBookingsTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton btnCancel = new JButton("Cancel Selected Booking");
        bottomPanel.add(btnCancel);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        loadMyBookings();

        btnCancel.addActionListener(e -> cancelBooking());

        return panel;
    }

    private void loadMyBookings() {
        if (bookingsTableModel == null) return;
        bookingsTableModel.setRowCount(0);
        List<String> bookings = FileHandler.readFromFile("bookings.txt");
        for (String line : bookings) {
            String[] data = line.split(",");
            // Only show bookings belonging to the logged-in customer
            if (data.length == 8 && data[1].equals(username)) {
                bookingsTableModel.addRow(new String[]{data[0], data[2], data[3], data[4], data[5], data[6], data[7]});
            }
        }
    }

    private void cancelBooking() {
        int selectedRow = myBookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel.");
            return;
        }

        String status = myBookingsTable.getValueAt(selectedRow, 6).toString();
        if (status.equals("Cancelled") || status.equals("Past")) {
            JOptionPane.showMessageDialog(this, "You can only cancel 'Upcoming' bookings.");
            return;
        }

        String dateStr = myBookingsTable.getValueAt(selectedRow, 2).toString();
        try {
            LocalDate bookingDate = LocalDate.parse(dateStr);
            LocalDate today = LocalDate.now();

            // Calculate days between today and the booking date
            long daysBetween = ChronoUnit.DAYS.between(today, bookingDate);

            if (daysBetween >= 3) {
                // Allowed to cancel
                String bookingIdToCancel = myBookingsTable.getValueAt(selectedRow, 0).toString();
                updateBookingStatusInFile(bookingIdToCancel, "Cancelled");
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully.");
                loadMyBookings(); // Refresh table
            } else {
                JOptionPane.showMessageDialog(this, "Cancellation failed! You must cancel at least 3 days before the event.", "Policy Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Error parsing booking date.");
        }
    }

    // Helper method to update a specific booking's status in the text file
    private void updateBookingStatusInFile(String targetBookingId, String newStatus) {
        List<String> allBookings = FileHandler.readFromFile("bookings.txt");
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("bookings.txt", false))) {
            for (String line : allBookings) {
                String[] data = line.split(",");
                if (data.length == 8 && data[0].equals(targetBookingId)) {
                    // Update the status (index 7)
                    data[7] = newStatus;
                    line = String.join(",", data);
                }
                writer.println(line);
            }
        } catch (Exception e) {
            System.out.println("Error updating booking status.");
        }
    }

    // ==========================================
    // TAB 3: REPORT ISSUE
    // ==========================================
    private JPanel createReportIssuePanel() {
        // Use a BorderLayout with some nice empty padding around the edges
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Create a simple form using GridLayout
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 20));

        formPanel.add(new JLabel("Hall ID (e.g., Auditorium):"));
        JTextField txtHallId = new JTextField();
        formPanel.add(txtHallId);

        formPanel.add(new JLabel("Issue Description:"));
        JTextField txtDescription = new JTextField();
        formPanel.add(txtDescription);

        JButton btnSubmit = new JButton("Submit Issue");
        formPanel.add(new JLabel("")); // Empty spacer label to push the button to the right
        formPanel.add(btnSubmit);

        // Put the form at the top (NORTH) of the tab
        panel.add(formPanel, BorderLayout.NORTH);

        // Button Action
        btnSubmit.addActionListener(e -> {
            String hallId = txtHallId.getText();
            String desc = txtDescription.getText();

            if (hallId.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in both the Hall ID and the Description.");
                return;
            }

            // Generate a random ID like "ISS-A1B2C"
            String issueId = "ISS-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();

            // Create the Issue object.
            // We set the assigned Scheduler to "Unassigned" and the status to "Open" by default.
            Issue newIssue = new Issue(issueId, username, hallId, desc, "Unassigned", "Open");

            // Save to issues.txt using our FileHandler
            FileHandler.writeToFile("issues.txt", newIssue.toFileFormat());

            JOptionPane.showMessageDialog(this, "Issue reported successfully! A manager will review it shortly.");

            // Clear the text fields for the next time
            txtHallId.setText("");
            txtDescription.setText("");
        });

        return panel;
    }
}