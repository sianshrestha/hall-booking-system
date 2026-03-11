import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class SchedulerDashboard extends JFrame {
    private String username;
    private JTable hallTable;
    private DefaultTableModel tableModel;

    // Input fields
    private JTextField txtHallId, txtCapacity, txtPrice;
    private JComboBox<String> cbHallType, cbStatus;

    private JTable scheduleTable;
    private DefaultTableModel scheduleTableModel;
    private JTextField txtSchedHallId, txtStartDate, txtStartTime, txtEndDate, txtEndTime, txtRemarks;
    private JComboBox<String> cbScheduleType;

    public SchedulerDashboard(String username) {
        this.username = username;
        setTitle("Scheduler Dashboard - Welcome, " + username);
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Hall Management", createHallManagementPanel());
        tabbedPane.addTab("Schedules & Maintenance", createSchedulePanel());
        add(tabbedPane, BorderLayout.CENTER);

        // Top Panel for Logout
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose(); // Close dashboard
            new LoginFrame().setVisible(true); // Return to login
        });
        topPanel.add(btnLogout);
        add(topPanel, BorderLayout.NORTH);

        // Load existing halls into the table when the dashboard opens
        loadHallsIntoTable();
    }

    private JPanel createHallManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // --- Left Panel: Input Form ---
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Hall Details"));

        formPanel.add(new JLabel(" Hall ID:"));
        txtHallId = new JTextField();
        formPanel.add(txtHallId);

        formPanel.add(new JLabel(" Hall Type:"));
        String[] types = {"Auditorium", "Banquet Hall", "Meeting Room"};
        cbHallType = new JComboBox<>(types);
        formPanel.add(cbHallType);

        formPanel.add(new JLabel(" Capacity:"));
        txtCapacity = new JTextField();
        formPanel.add(txtCapacity);

        formPanel.add(new JLabel(" Price Per Hour (RM):"));
        txtPrice = new JTextField();
        formPanel.add(txtPrice);

        formPanel.add(new JLabel(" Status:"));
        String[] statuses = {"Available", "Under Maintenance"};
        cbStatus = new JComboBox<>(statuses);
        formPanel.add(cbStatus);

        JButton btnAdd = new JButton("Add Hall");
        JButton btnDelete = new JButton("Delete Selected Hall");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(formPanel, BorderLayout.NORTH);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(leftPanel, BorderLayout.WEST);

        // --- Center Panel: Table ---
        String[] columns = {"Hall ID", "Type", "Capacity", "Price/Hr", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        hallTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(hallTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // --- Button Actions ---
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addHall();
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteHall();
            }
        });

        return panel;
    }

    // Method to read from halls.txt and populate the JTable
    private void loadHallsIntoTable() {
        tableModel.setRowCount(0); // Clear existing rows
        List<String> halls = FileHandler.readFromFile("halls.txt");
        for (String line : halls) {
            String[] data = line.split(",");
            if (data.length == 5) {
                tableModel.addRow(data);
            }
        }
    }

    // Method to add a new hall
    private void addHall() {
        String id = txtHallId.getText();
        String type = cbHallType.getSelectedItem().toString();
        String capacity = txtCapacity.getText();
        String price = txtPrice.getText();
        String status = cbStatus.getSelectedItem().toString();

        if (id.isEmpty() || capacity.isEmpty() || price.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        // Create a Hall object to format the string
        Hall newHall = new Hall(id, type, Integer.parseInt(capacity), Double.parseDouble(price), status);

        // Add to Table
        tableModel.addRow(new String[]{id, type, capacity, price, status});

        // Append to text file using our FileHandler
        FileHandler.writeToFile("halls.txt", newHall.toFileFormat());

        // Clear inputs
        txtHallId.setText("");
        txtCapacity.setText("");
        txtPrice.setText("");
        JOptionPane.showMessageDialog(this, "Hall added successfully!");
    }

    // Method to delete a selected hall
    private void deleteHall() {
        int selectedRow = hallTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a hall from the table to delete.");
            return;
        }

        // Remove from table model
        tableModel.removeRow(selectedRow);

        // Overwrite the text file with the updated table data
        updateHallsFile();
        JOptionPane.showMessageDialog(this, "Hall deleted successfully!");
    }

    // Method to save the current state of the JTable back to halls.txt
    private void updateHallsFile() {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("halls.txt", false))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String id = tableModel.getValueAt(i, 0).toString();
                String type = tableModel.getValueAt(i, 1).toString();
                String capacity = tableModel.getValueAt(i, 2).toString();
                String price = tableModel.getValueAt(i, 3).toString();
                String status = tableModel.getValueAt(i, 4).toString();
                writer.println(id + "," + type + "," + capacity + "," + price + "," + status);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating file: " + e.getMessage());
        }
    }

    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // --- Left Panel: Input Form ---
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Schedule Details"));

        formPanel.add(new JLabel(" Hall ID:"));
        txtSchedHallId = new JTextField();
        formPanel.add(txtSchedHallId);

        formPanel.add(new JLabel(" Schedule Type:"));
        String[] types = {"Availability", "Maintenance"};
        cbScheduleType = new JComboBox<>(types);
        formPanel.add(cbScheduleType);

        formPanel.add(new JLabel(" Start Date (YYYY-MM-DD):"));
        txtStartDate = new JTextField();
        formPanel.add(txtStartDate);

        formPanel.add(new JLabel(" Start Time (HH:MM):"));
        txtStartTime = new JTextField();
        formPanel.add(txtStartTime);

        formPanel.add(new JLabel(" End Date (YYYY-MM-DD):"));
        txtEndDate = new JTextField();
        formPanel.add(txtEndDate);

        formPanel.add(new JLabel(" End Time (HH:MM):"));
        txtEndTime = new JTextField();
        formPanel.add(txtEndTime);

        formPanel.add(new JLabel(" Remarks (Optional):"));
        txtRemarks = new JTextField();
        formPanel.add(txtRemarks);

        JButton btnAddSchedule = new JButton("Save Schedule");
        formPanel.add(new JLabel("")); // Empty cell for spacing
        formPanel.add(btnAddSchedule);

        panel.add(formPanel, BorderLayout.WEST);

        // --- Center Panel: Table ---
        String[] columns = {"Hall ID", "Type", "Start Date", "Start Time", "End Date", "End Time", "Remarks"};
        scheduleTableModel = new DefaultTableModel(columns, 0);
        scheduleTable = new JTable(scheduleTableModel);
        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Load existing schedules from text file
        loadSchedulesIntoTable();

        // --- Button Action ---
        btnAddSchedule.addActionListener(e -> addSchedule());

        return panel;
    }

    private void loadSchedulesIntoTable() {
        scheduleTableModel.setRowCount(0);
        java.util.List<String> schedules = FileHandler.readFromFile("schedules.txt");
        for (String line : schedules) {
            String[] data = line.split(",");
            if (data.length >= 7) {
                scheduleTableModel.addRow(data);
            }
        }
    }

    private void addSchedule() {
        String hallId = txtSchedHallId.getText();
        String type = cbScheduleType.getSelectedItem().toString();
        String startDate = txtStartDate.getText();
        String startTime = txtStartTime.getText();
        String endDate = txtEndDate.getText();
        String endTime = txtEndTime.getText();
        String remarks = txtRemarks.getText();

        if (hallId.isEmpty() || startDate.isEmpty() || startTime.isEmpty() || endDate.isEmpty() || endTime.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all mandatory date and time fields.");
            return;
        }

        // Create the Schedule object
        Schedule newSchedule = new Schedule(hallId, type, startDate, startTime, endDate, endTime, remarks);

        // Add to Table Model
        scheduleTableModel.addRow(new String[]{hallId, type, startDate, startTime, endDate, endTime, newSchedule.toFileFormat().split(",")[6]});

        // Save to file
        FileHandler.writeToFile("schedules.txt", newSchedule.toFileFormat());

        // Clear inputs
        txtSchedHallId.setText(""); txtStartDate.setText(""); txtStartTime.setText("");
        txtEndDate.setText(""); txtEndTime.setText(""); txtRemarks.setText("");

        JOptionPane.showMessageDialog(this, "Schedule saved successfully!");
    }
}