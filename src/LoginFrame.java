// LoginFrame.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Hall Symphony - Login");
        setSize(300, 200);
        // EXIT_ON_CLOSE means if they close the login screen, the whole app shuts down
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // The main layout is 4 rows, 1 column
        setLayout(new GridLayout(4, 1, 5, 5));

        // Using sub-panels (JPanel) to group labels and text fields together neatly
        JPanel userPanel = new JPanel();
        userPanel.add(new JLabel("Username: "));
        usernameField = new JTextField(15);
        userPanel.add(usernameField);

        JPanel passPanel = new JPanel();
        passPanel.add(new JLabel("Password: "));
        passwordField = new JPasswordField(15);
        passPanel.add(passwordField);

        JPanel btnPanel = new JPanel();
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        // Add all sub-panels to the main frame
        add(new JLabel("Welcome to Hall Symphony Booking!", SwingConstants.CENTER));
        add(userPanel);
        add(passPanel);
        add(btnPanel);

        // Event Listener: Opens the Registration screen
        registerBtn.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });

        // Event Listener: Triggers the login check
        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
    }

    // Contains the core authentication logic
    private void performLogin() {
        String inputUser = usernameField.getText();
        String inputPass = new String(passwordField.getPassword());

        // Validation check
        if (inputUser.isEmpty() || inputPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        // Read the text file line by line
        List<String> users = FileHandler.readFromFile("users.txt");
        boolean loggedIn = false;

        // Loop through every user record in the text file
        for (String line : users) {
            // Split the comma-separated string into an array
            // Example: ["admin", "admin123", "Administrator", "ADM001"]
            String[] userData = line.split(",");

            // Ensure data line isn't corrupted (must have at least User, Pass, Role)
            if (userData.length >= 3) {
                String savedUser = userData[0];
                String savedPass = userData[1];
                String role = userData[2];

                // Check if the typed credentials match the saved credentials
                if (inputUser.equals(savedUser) && inputPass.equals(savedPass)) {
                    loggedIn = true;
                    JOptionPane.showMessageDialog(this, "Login Successful! Role: " + role);
                    dispose(); // Close login window

                    // Route to specific dashboards based on their role string
                    openDashboard(role, savedUser);
                    break; // Stop searching the file, we found our user!
                }
            }
        }

        // If the loop finished and loggedIn is still false, credentials were wrong
        if (!loggedIn) {
            JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper method to instantiate the correct UI based on role
    private void openDashboard(String role, String username) {
        switch (role) {
            case "Customer":
                new CustomerDashboard(username).setVisible(true);
                break;
            case "Scheduler":
                new SchedulerDashboard(username).setVisible(true);
                break;
            case "Administrator":
                new AdminDashboard(username).setVisible(true);
                break;
            case "Manager":
                new ManagerDashboard(username).setVisible(true);
                break;
            default:
                System.out.println("Unknown role.");
        }
    }

    // The main method serves as the entry point for our entire GUI application.
    public static void main(String[] args) {
        // SwingUtilities.invokeLater ensures that our GUI is created and updated
        // on the special Event Dispatch Thread (EDT), preventing freezing or crashes.
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}