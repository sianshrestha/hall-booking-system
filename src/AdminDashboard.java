// AdminDashboard.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.ArrayList;

// Inherits from JFrame for the main window
public class AdminDashboard extends JFrame {
    private String username;

    // Table Models hold the actual data for the JTables
    private DefaultTableModel schedulerTableModel;
    private DefaultTableModel userTableModel;
    private DefaultTableModel bookingTableModel;

    // JTables are the visual representation of the Table Models
    private JTable schedulerTable;
    private JTable userTable;
    private JTable bookingTable;

    public AdminDashboard(String username) {
        this.username = username;
        setTitle("Administrator Dashboard - Welcome, " + username);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // JTabbedPane allows us to organize complex UIs into clean, separate tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Scheduler Management", createSchedulerPanel());
        tabbedPane.addTab("User Management", createUserPanel());
        tabbedPane.addTab("All Bookings", createBookingPanel());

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

        // Load data AFTER all UI components are built to avoid NullPointerExceptions
        loadUsersIntoTables();
    }

    // ==========================================
    // TAB 1: SCHEDULER STAFF MANAGEMENT
    // ==========================================
    private JPanel createSchedulerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Form to Add Schedulers
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Scheduler"));

        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JTextField txtStaffId = new JTextField();

        formPanel.add(new JLabel(" Username:")); formPanel.add(txtUser);
        formPanel.add(new JLabel(" Password:")); formPanel.add(txtPass);
        formPanel.add(new JLabel(" Staff ID:")); formPanel.add(txtStaffId);

        JButton btnAdd = new JButton("Add Scheduler");
        formPanel.add(new JLabel("")); formPanel.add(btnAdd);
        panel.add(formPanel, BorderLayout.WEST);

        // Define table columns
        String[] columns = {"Username", "Password", "Role", "Staff ID"};
        schedulerTableModel = new DefaultTableModel(columns, 0);
        schedulerTable = new JTable(schedulerTableModel);
        // JScrollPane adds scrollbars to the table if the data exceeds the visual space
        panel.add(new JScrollPane(schedulerTable), BorderLayout.CENTER);

        // Bottom Panel for Deleting
        JPanel bottomPanel = new JPanel();
        JButton btnDelete = new JButton("Delete Selected Scheduler");
        bottomPanel.add(btnDelete);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Event Handling for Adding a Scheduler
        btnAdd.addActionListener(e -> {
            String u = txtUser.getText();
            String p = new String(txtPass.getPassword());
            String id = txtStaffId.getText();

            if(u.isEmpty() || p.isEmpty() || id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields.");
                return;
            }

            // Create object and save to file
            Scheduler newStaff = new Scheduler(u, p, id);
            FileHandler.writeToFile("users.txt", newStaff.toFileFormat());
            JOptionPane.showMessageDialog(this, "Scheduler Added!");

            txtUser.setText(""); txtPass.setText(""); txtStaffId.setText("");
            loadUsersIntoTables(); // Refresh tables dynamically
        });

        // Event Handling for Deleting
        btnDelete.addActionListener(e -> deleteUser(schedulerTable, schedulerTableModel));

        return panel;
    }

    // ==========================================
    // TAB 2: USER MANAGEMENT (With Search Filter)
    // ==========================================
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Filter Bar UI
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter Users: "));
        JTextField txtFilter = new JTextField(20);
        filterPanel.add(txtFilter);
        panel.add(filterPanel, BorderLayout.NORTH);

        // Table Setup
        String[] columns = {"Username", "Password", "Role", "Extra Info 1", "Extra Info 2"};
        userTableModel = new DefaultTableModel(columns, 0);
        userTable = new JTable(userTableModel);

        // --- FILTERING LOGIC ---
        // TableRowSorter allows us to instantly hide/show rows based on search text
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(userTableModel);
        userTable.setRowSorter(sorter);

        // KeyListener listens to every single keystroke typed into the filter box
        txtFilter.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = txtFilter.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null); // Show everything if box is empty
                } else {
                    // (?i) makes the search case-insensitive
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        // Delete Button Setup
        JPanel bottomPanel = new JPanel();
        JButton btnDelete = new JButton("Delete Selected User");
        bottomPanel.add(btnDelete);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnDelete.addActionListener(e -> deleteUser(userTable, userTableModel));

        return panel;
    }

    // ==========================================
    // TAB 3: BOOKING MANAGEMENT
    // ==========================================
    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Filter Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter Bookings (e.g., by Customer or Status): "));
        JTextField txtFilter = new JTextField(20);
        filterPanel.add(txtFilter);
        panel.add(filterPanel, BorderLayout.NORTH);

        String[] columns = {"Booking ID", "Customer", "Hall ID", "Date", "Start", "End", "Total (RM)", "Status"};
        bookingTableModel = new DefaultTableModel(columns, 0);
        bookingTable = new JTable(bookingTableModel);

        // Add sorting/filtering capability (Same as User Panel)
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(bookingTableModel);
        bookingTable.setRowSorter(sorter);

        txtFilter.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = txtFilter.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        loadBookings();

        return panel;
    }

    // ==========================================
    // HELPER METHODS (File I/O & Table Binding)
    // ==========================================
    private void loadUsersIntoTables() {
        // Clear existing rows before loading to avoid duplicates
        schedulerTableModel.setRowCount(0);
        userTableModel.setRowCount(0);

        List<String> users = FileHandler.readFromFile("users.txt");
        for (String line : users) {
            String[] data = line.split(",");
            if (data.length >= 3) {
                // Add everyone to the All Users table
                String extra1 = data.length > 3 ? data[3] : "";
                String extra2 = data.length > 4 ? data[4] : "";
                userTableModel.addRow(new String[]{data[0], data[1], data[2], extra1, extra2});

                // Add ONLY Schedulers to the Scheduler table
                if (data[2].equals("Scheduler")) {
                    schedulerTableModel.addRow(new String[]{data[0], data[1], data[2], extra1});
                }
            }
        }
    }

    private void loadBookings() {
        bookingTableModel.setRowCount(0);
        List<String> bookings = FileHandler.readFromFile("bookings.txt");
        for (String line : bookings) {
            String[] data = line.split(",");
            if (data.length == 8) {
                bookingTableModel.addRow(data);
            }
        }
    }

    // Master deletion method used by both user tabs
    private void deleteUser(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to delete.");
            return;
        }

        // Convert view index to model index. 
        // This is CRITICAL because if the table is currently filtered/sorted, 
        // row 0 on the screen might be row 5 in the actual underlying data model.
        int modelRow = table.convertRowIndexToModel(selectedRow);
        String usernameToDelete = model.getValueAt(modelRow, 0).toString();

        // 1. Read all users
        List<String> allUsers = FileHandler.readFromFile("users.txt");
        List<String> updatedUsers = new ArrayList<>();

        // 2. Keep everyone EXCEPT the one we are deleting
        for (String line : allUsers) {
            String[] data = line.split(",");
            if (!data[0].equals(usernameToDelete)) {
                updatedUsers.add(line);
            }
        }

        // 3. Overwrite the file completely with the updated list
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("users.txt", false))) {
            for (String userLine : updatedUsers) {
                writer.println(userLine);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting user.");
            return; // Stop if there is an IO error
        }

        JOptionPane.showMessageDialog(this, "User deleted successfully.");
        loadUsersIntoTables(); // Refresh UI after successful deletion
    }
}