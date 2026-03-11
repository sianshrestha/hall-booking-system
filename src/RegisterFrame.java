// RegisterFrame.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Inherits from JFrame to create a standard GUI window
public class RegisterFrame extends JFrame {
    // UI Components declared at the class level so our methods can access them
    private JTextField usernameField;
    private JPasswordField passwordField; // Hides text as dots for security
    private JTextField emailField;
    private JTextField phoneField;

    // Constructor: Sets up the visual layout of the registration screen
    public RegisterFrame() {
        setTitle("Customer Registration");
        setSize(350, 300);
        // DISPOSE_ON_CLOSE means closing this window won't kill the whole app, 
        // just this specific screen.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null); // Centers the window on the monitor

        // GridLayout organizes our components into a neat 5-row, 2-column grid
        setLayout(new GridLayout(5, 2, 10, 10));

        // Initializing and adding UI Components to the grid
        add(new JLabel(" Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel(" Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        add(new JLabel(" Email:"));
        emailField = new JTextField();
        add(emailField);

        add(new JLabel(" Phone Number:"));
        phoneField = new JTextField();
        add(phoneField);

        JButton registerBtn = new JButton("Register");
        JButton cancelBtn = new JButton("Cancel");

        add(registerBtn);
        add(cancelBtn);

        // EVENT HANDLING: What happens when "Cancel" is clicked?
        // This uses a modern Java "Lambda Expression" (e ->) for shorter code.
        cancelBtn.addActionListener(e -> {
            dispose(); // Destroy this registration window
            new LoginFrame().setVisible(true); // Open a fresh login window
        });

        // EVENT HANDLING: What happens when "Register" is clicked?
        // This uses the traditional Anonymous Inner Class method to listen for clicks.
        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerUser(); // Call our helper method below
            }
        });
    }

    // Helper method to process the registration logic
    private void registerUser() {
        // 1. Extract the text the user typed in
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String email = emailField.getText();
        String phone = phoneField.getText();

        // 2. Input Validation: Prevent the user from submitting an empty form
        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return; // Stop the process here
        }

        // 3. Object Creation: Create a new Customer object with the valid data
        Customer newCustomer = new Customer(username, password, email, phone);

        // 4. File I/O: Ask our FileHandler utility to save this customer to the database
        FileHandler.writeToFile("users.txt", newCustomer.toFileFormat());

        // 5. Success UI update
        JOptionPane.showMessageDialog(this, "Registration Successful! Please login.");
        dispose(); // Close registration screen
        new LoginFrame().setVisible(true); // Go back to login screen
    }
}