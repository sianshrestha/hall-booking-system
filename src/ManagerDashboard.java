import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.ArrayList;

public class ManagerDashboard extends JFrame {
    private String username;

    // Sales UI
    private JTable salesTable;
    private DefaultTableModel salesTableModel;
    private JLabel lblTotalSales;
    private JComboBox<String> cbTimeFilter;

    // Issues UI
    private JTable issuesTable;
    private DefaultTableModel issuesTableModel;
    private JComboBox<String> cbAssignScheduler;
    private JComboBox<String> cbIssueStatus;

    public ManagerDashboard(String username) {
        this.username = username;
        setTitle("Manager Dashboard - Welcome, " + username);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Sales Dashboard", createSalesPanel());
        tabbedPane.addTab("Maintenance & Issues", createIssuesPanel());

        add(tabbedPane, BorderLayout.CENTER);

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
    // TAB 1: SALES DASHBOARD
    // ==========================================
    private JPanel createSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Top Filter Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter Sales By: "));
        String[] filters = {"All Time", "This Year", "This Month", "This Week"};
        cbTimeFilter = new JComboBox<>(filters);
        filterPanel.add(cbTimeFilter);
        panel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Booking ID", "Date", "Hall ID", "Amount (RM)"};
        salesTableModel = new DefaultTableModel(columns, 0);
        salesTable = new JTable(salesTableModel);
        panel.add(new JScrollPane(salesTable), BorderLayout.CENTER);

        // Bottom Total Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotalSales = new JLabel("Total Sales: RM 0.00");
        lblTotalSales.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(lblTotalSales);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Load Initial Data
        loadSalesData("All Time");

        // Action Listener for Filter
        cbTimeFilter.addActionListener(e -> loadSalesData(cbTimeFilter.getSelectedItem().toString()));

        return panel;
    }

    private void loadSalesData(String timeFilter) {
        salesTableModel.setRowCount(0);
        double totalSales = 0.0;
        LocalDate today = LocalDate.now();

        List<String> bookings = FileHandler.readFromFile("bookings.txt");
        for (String line : bookings) {
            String[] data = line.split(",");
            // Ensure valid data and that the booking wasn't cancelled
            if (data.length == 8 && !data[7].equals("Cancelled")) {
                LocalDate bookingDate = LocalDate.parse(data[3]);
                boolean include = false;

                switch (timeFilter) {
                    case "All Time":
                        include = true;
                        break;
                    case "This Year":
                        if (bookingDate.getYear() == today.getYear()) include = true;
                        break;
                    case "This Month":
                        if (bookingDate.getYear() == today.getYear() && bookingDate.getMonthValue() == today.getMonthValue()) include = true;
                        break;
                    case "This Week":
                        int currentWeek = today.get(ChronoField.ALIGNED_WEEK_OF_YEAR);
                        int bookingWeek = bookingDate.get(ChronoField.ALIGNED_WEEK_OF_YEAR);
                        if (bookingDate.getYear() == today.getYear() && currentWeek == bookingWeek) include = true;
                        break;
                }

                if (include) {
                    double amount = Double.parseDouble(data[6]);
                    totalSales += amount;
                    salesTableModel.addRow(new String[]{data[0], data[3], data[2], String.format("%.2f", amount)});
                }
            }
        }
        lblTotalSales.setText("Total Sales: RM " + String.format("%.2f", totalSales));
    }

    // ==========================================
    // TAB 2: MAINTENANCE & ISSUES
    // ==========================================
    private JPanel createIssuesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Table
        String[] columns = {"Issue ID", "Customer", "Hall ID", "Description", "Assigned Scheduler", "Status"};
        issuesTableModel = new DefaultTableModel(columns, 0);
        issuesTable = new JTable(issuesTableModel);
        panel.add(new JScrollPane(issuesTable), BorderLayout.CENTER);

        // Bottom Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        actionPanel.add(new JLabel("Assign Scheduler: "));
        cbAssignScheduler = new JComboBox<>();
        loadSchedulersIntoDropdown();
        actionPanel.add(cbAssignScheduler);

        actionPanel.add(new JLabel("  Set Status: "));
        String[] statuses = {"In progress", "Done", "Closed", "Cancelled"};
        cbIssueStatus = new JComboBox<>(statuses);
        actionPanel.add(cbIssueStatus);

        JButton btnUpdate = new JButton("Update Selected Issue");
        actionPanel.add(btnUpdate);

        panel.add(actionPanel, BorderLayout.SOUTH);

        loadIssuesData();

        // Update Action
        btnUpdate.addActionListener(e -> updateIssue());

        return panel;
    }

    private void loadSchedulersIntoDropdown() {
        cbAssignScheduler.addItem("Unassigned");
        List<String> users = FileHandler.readFromFile("users.txt");
        for (String line : users) {
            String[] data = line.split(",");
            if (data.length >= 3 && data[2].equals("Scheduler")) {
                cbAssignScheduler.addItem(data[0]); // Add scheduler username
            }
        }
    }

    private void loadIssuesData() {
        issuesTableModel.setRowCount(0);
        List<String> issues = FileHandler.readFromFile("issues.txt");
        for (String line : issues) {
            String[] data = line.split(",");
            if (data.length == 6) {
                issuesTableModel.addRow(data);
            }
        }
    }

    private void updateIssue() {
        int selectedRow = issuesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an issue to update.");
            return;
        }

        String targetIssueId = issuesTable.getValueAt(selectedRow, 0).toString();
        String newScheduler = cbAssignScheduler.getSelectedItem().toString();
        String newStatus = cbIssueStatus.getSelectedItem().toString();

        List<String> allIssues = FileHandler.readFromFile("issues.txt");
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("issues.txt", false))) {
            for (String line : allIssues) {
                String[] data = line.split(",");
                if (data.length == 6 && data[0].equals(targetIssueId)) {
                    data[4] = newScheduler;
                    data[5] = newStatus;
                    line = String.join(",", data);
                }
                writer.println(line);
            }
            JOptionPane.showMessageDialog(this, "Issue updated successfully!");
            loadIssuesData(); // Refresh table
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating issue.");
        }
    }
}
