// FileHandler.java
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    // Method to write a line to a specified text file
    public static void writeToFile(String filename, String data) {
        // The 'true' parameter enables appending to the file instead of overwriting
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(data);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    // Method to read all lines from a text file
    public static List<String> readFromFile(String filename) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found, a new one will be created upon writing.");
        } catch (IOException e) {
            System.out.println("Error reading from file: " + e.getMessage());
        }
        return lines;
    }
}