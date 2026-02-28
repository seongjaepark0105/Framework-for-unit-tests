package test;

public class ExceptionTestResult extends TestResult {

    public static final String DEFAULT_MESSAGE = "Test Caused an Exception";

    public ExceptionTestResult() {
        super("EXCEPTION", DEFAULT_MESSAGE);
    }

    public ExceptionTestResult(String msg) {
        super("EXCEPTION", msg);
    }

    @Override
    public String toHtml() {
        String message = this.getErrorMessage();
        // Requirement: If no message, the cell should be blank (not "null")
        String displayMessage = (message == null || message.isEmpty()) ? "" : message;

        // Build HTML row
        StringBuilder html = new StringBuilder("<tr class=\"exception-row\">"); 
        
        html.append("<td class=\"id-cell\">").append(this.getTestId()).append("</td>");
        html.append("<td class=\"result-cell\">").append(this.type).append("</td>");
        html.append("<td>").append(displayMessage).append("</td>"); 

        html.append("</tr>");
        return html.toString();
    }
}
