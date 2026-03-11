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
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 5, 5));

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

        add(new JLabel("Welcome to Hall Symphony Booking!", SwingConstants.CENTER));
        add(userPanel);
        add(passPanel);
        add(btnPanel);

        // Open Register Frame when clicked
        registerBtn.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });

        // Handle Login Logic
        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
    }

    private void performLogin() {
        String inputUser = usernameField.getText();
        String inputPass = new String(passwordField.getPassword());

        if (inputUser.isEmpty() || inputPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        // Fetch all users from the text file
        List<String> users = FileHandler.readFromFile("users.txt");
        boolean loggedIn = false;

        for (String line : users) {
            String[] userData = line.split(",");
            // Ensure data line has at least Username, Password, and Role
            if (userData.length >= 3) {
                String savedUser = userData[0];
                String savedPass = userData[1];
                String role = userData[2];

                if (inputUser.equals(savedUser) && inputPass.equals(savedPass)) {
                    loggedIn = true;
                    JOptionPane.showMessageDialog(this, "Login Successful! Role: " + role);
                    dispose(); // Close login window

                    // Route to specific dashboards based on role
                    openDashboard(role, savedUser);
                    break;
                }
            }
        }

        if (!loggedIn) {
            JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDashboard(String role, String username) {
        switch (role) {
            case "Customer":
                new CustomerDashboard(username).setVisible(true);
                System.out.println("Opening Customer Dashboard...");
                break;
            case "Scheduler":
                new SchedulerDashboard(username).setVisible(true);
                System.out.println("Opening Scheduler Dashboard...");
                break;
            case "Administrator":
                new AdminDashboard(username).setVisible(true);
                System.out.println("Opening Admin Dashboard...");
                break;
            case "Manager":
                new ManagerDashboard(username).setVisible(true);
                System.out.println("Opening Manager Dashboard...");
                break;
            default:
                System.out.println("Unknown role.");
        }
    }

    // Main method to launch the application
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}