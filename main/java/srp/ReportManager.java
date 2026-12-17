package srp;

import srp.ReportOutput;
import srp.StatisticsCalculator;

import java.util.List;

public class ReportManager {
    private final StatisticsCalculator calculator = new StatisticsCalculator();
    private final ReportOutput output = new ReportOutput();

    public void generateReport(List<Integer> data) {
        int sum = calculator.calculateSum(data);
        double avg = calculator.calculateAverage(data);

        String report = output.format(sum, avg);
        output.printToConsole(report);
        output.saveToFile(report, "report.txt");
    }
}
