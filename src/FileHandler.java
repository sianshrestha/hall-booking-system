// FileHandler.java
// This is a Utility class that manages all reading and writing to our .txt databases.
// Centralizing this code prevents repetition and keeps our database logic separate from our UI logic.
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    // Method to safely write a string of data to a specified text file.
    public static void writeToFile(String filename, String data) {
        // We use try-with-resources to automatically close the writer when finished.
        // The 'true' parameter in FileWriter enables "append" mode, adding to the bottom
        // of the file instead of wiping it completely clean.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(data);
            writer.newLine(); // Adds a line break for the next entry
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    // Method to read all lines from a text file and return them as a List of Strings.
    public static List<String> readFromFile(String filename) {
        List<String> lines = new ArrayList<>();

        // BufferedReader efficiently reads text from the file line by line
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            // Keep reading until we reach the end of the file (null)
            while ((line = reader.readLine()) != null) {
                lines.add(line); // Add each line to our list
            }
        } catch (FileNotFoundException e) {
            // It is okay if the file doesn't exist yet; it just means the database is empty.
            // A new file will be automatically created the first time we write to it.
            System.out.println("File not found, a new one will be created upon writing.");
        } catch (IOException e) {
            System.out.println("Error reading from file: " + e.getMessage());
        }
        return lines; // Return the collected data
    }
}