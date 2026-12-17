package srp;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class ReportOutput {

    public String format(int sum, double average) {
        return "=== Report ===\n" +
                "Sum: " + sum + "\n" +
                "Average: " + average + "\n" +
                "Generated at: " + LocalDateTime.now() + "\n";
    }

    public void printToConsole(String report) {
        System.out.print(report);
    }

    public void saveToFile(String report, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(report);
            System.out.println("Report saved to " + filePath);
        } catch (IOException e) {
            System.out.println("Error writing report file: " + e.getMessage());
        }
    }
}
