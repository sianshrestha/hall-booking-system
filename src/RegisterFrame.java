import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JTextField phoneField;

    public RegisterFrame() {
        setTitle("Customer Registration");
        setSize(350, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null); // Centers the window
        setLayout(new GridLayout(5, 2, 10, 10)); // Grid layout for neat forms

        // Create UI Components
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

        // Action listener for Cancel button
        cancelBtn.addActionListener(e -> {
            dispose(); // Close this window
            new LoginFrame().setVisible(true); // Go back to login
        });

        // Action listener for Register button
        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String email = emailField.getText();
        String phone = phoneField.getText();

        // Basic input validation
        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create a new Customer object
        Customer newCustomer = new Customer(username, password, email, phone);

        // Save to users.txt using our FileHandler
        FileHandler.writeToFile("users.txt", newCustomer.toFileFormat());

        JOptionPane.showMessageDialog(this, "Registration Successful! Please login.");
        dispose();
        new LoginFrame().setVisible(true);
    }
}
