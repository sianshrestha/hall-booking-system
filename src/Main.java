// Main.java
// This class can be used as the standard entry point of the application.
public class Main {
    public static void main(String[] args) {
        // We delegate the launch of the application to the LoginFrame's main method.
        // This ensures the GUI is initialized on the correct thread.
        LoginFrame.main(args);
    }
}