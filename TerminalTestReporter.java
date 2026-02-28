package test;

import java.util.List;

public class TerminalTestReporter implements TestReporter {

    @Override
    public void generateReport(List<TestResult> passed, List<TestResult> failed, List<TestResult> exception) {
        System.out.println("\n----- TEST REPORT -----");

        System.out.println("\nPASSED TESTS:");
        for (TestResult result : passed) {
            System.out.println(result.toString());
        }

        System.out.println("\nFAILED TESTS:");
        for (TestResult result : failed) {
            System.out.println(result.toString());
        }

        System.out.println("\nEXCEPTION TESTS:");
        for (TestResult result : exception) {
            System.out.println(result.toString());
        }

        System.out.println("\n----- END OF REPORT -----");
    }
}
