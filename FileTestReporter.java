package test;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class FileTestReporter implements TestReporter {

    private String filename;

    public FileTestReporter(String filename) {
        // take the filename as parameter
        this.filename = filename;
    }

    @Override
    public void generateReport(List<TestResult> passed, List<TestResult> failed, List<TestResult> exception) {
        // open the file and write each test result into it

        // Use try and catch to handle potential IOExceptions
        try (
            // FileWriter opens or creates the file. The default is to overwrite existing content.
            FileWriter fileWriter = new FileWriter(this.filename);
            // PrintWriter provides convenient methods like println() for text writing
            PrintWriter writer = new PrintWriter(fileWriter);
        )   {
            // Open HTML structure
            writeHtmlHeader(writer);

            // Write Passed Tests Table
            writeResultsTable(writer, "Passed Tests", "passed", passed, 2);

            // Write Failed Tests Table
            writeResultsTable(writer, "Failed Tests", "failed", failed, 3);

            // Write Exception Tests Table
            writeResultsTable(writer, "Exception Tests", "exception", exception, 3);
            
            // Close HTML Document Structure
            writeHtmlFooter(writer);
        
        } catch (IOException e) {
            System.err.println("Error generating HTML report to file " + this.filename + ": " + e.getMessage());
        }
    }

    // Helper method to write the HTML document header
    private void writeHtmlHeader(PrintWriter writer) {
        writer.println("<!DOCTYPE html>");
        writer.println("<html>");
        writer.println("<head>");
        writer.println("<title>Test Report</title>");
        writer.println("<style>");
        // Basic CSS for readability and styling the table
        writer.println("body { font-family: Arial, sans-serif; margin: 20px; }");
        writer.println("h1 { color: #333; }");
        writer.println("h2 { border-bottom: 2px solid #ccc; padding-bottom: 5px; }");
        writer.println("table { width: 80%; border-collapse: collapse; margin-top: 15px; }");
        writer.println("th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }");
        writer.println("th { background-color: #f2f2f2; }");
        // Section headers
        writer.println(".section-header { text-align: center; font-weight: bold; background-color: #e0e0e0; }");
        // Add classes for row-specific coloring (assuming TestResult.toHtml() uses them)
        writer.println(".passed-row { background-color: #d4edda; }"); // Light green
        writer.println(".failed-row { background-color: #f8d7da; }"); // Light red
        writer.println(".exception-row { background-color: #fff3cd; }"); // Light yellow
        writer.println("</style>");
        writer.println("</head>");
        writer.println("<body>");
        writer.println("<h1>Automated Test Execution Report</h1>");
    }

    // Helper method to write a complete table for a list of results
    private void writeResultsTable(PrintWriter writer, String title, String typeClass, List<TestResult> results, int columns) {
        writer.println("<h2 class=\"" + typeClass + "-header\">" + title + " (" + results.size() + ")</h2>");
        
        if (results.isEmpty()) {
             writer.println("<p>No " + title.toLowerCase() + " to report.</p>");
             return;
        }

        writer.println("<table class=\"" + typeClass + "-table\">");
        
        // Use the correct header based on the number of columns required
        if (columns == 2) {
            writePassedTableHeader(writer);
        } else {
            writeStandardTableHeader(writer);
        }
        
        // Iterate through the list and use the TestResult's toHtml() method
        for (TestResult result : results) {
            writer.println(result.toHtml());
        }

        writer.println("</table>");
    }

    // Helper method to write the table header row for Passed Tests (2 columns)
    private void writePassedTableHeader(PrintWriter writer) {
        writer.println("<tr>");
        writer.println("<th>Test ID</th>");
        writer.println("<th>Result Type</th>");
        writer.println("</tr>");
    }

    // Helper method to write the table header row for Failed/Exception Tests (3 columns)
    private void writeStandardTableHeader(PrintWriter writer) {
        writer.println("<tr>");
        writer.println("<th>Test ID</th>");
        writer.println("<th>Result Type</th>");
        writer.println("<th>Message</th>");
        writer.println("</tr>");
    }

    // Helper method to write the HTML document footer
    private void writeHtmlFooter(PrintWriter writer) {
        writer.println("</body>");
        writer.println("</html>");
    }
}
