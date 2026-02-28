package test;

public class PassedTestResult extends TestResult {
    public static final String DEFAULT_MESSAGE = "Test Passed";
    
    public PassedTestResult() {
        super("PASSED", DEFAULT_MESSAGE);
    }

    public PassedTestResult(String msg) {
        super("PASSED", msg);
    }

    @Override
    public String toHtml() {

        // Build HTML row
        StringBuilder html = new StringBuilder("<tr class=\"passed-row\">");
        
        html.append("<td class=\"id-cell\">").append(this.getTestId()).append("</td>");
        html.append("<td class=\"result-cell\">").append(this.type).append("</td>");

        html.append("</tr>");
        return html.toString();
    }
    
}
