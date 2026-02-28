package test;

import java.util.ArrayList;
import java.util.HashMap;

public class TestControllerImpl implements TestController {

    // Inner Class for Comparison
    /**
     * Encapsulates a Test object and its rank.
     */
    private static class RankedTest {
        public final Test test;
        public final double rank;

        public RankedTest(Test test, double rank) {
            this.test = test;
            this.rank = rank;
        }
    }
    // DECISION: Need a way to store tests with their ranks
    private final ArrayList<RankedTest> allTests; // Main dynamic storage of tests
    private final HashMap<String, RankedTest> testMap; // For quick lookup by test ID
    private final ArrayList<String> allowedTestList; // List of allowed test IDs

    private boolean isHtmlReport = false;
    private String reportFilename;

    public TestControllerImpl(String arr[]) {

        int testIdIndex = 0;

        // Check for the "-h" option at index 0
        if (arr.length > 0 && arr[0].equals("-h")) {
            if (arr.length >= 2) {
                // If -h is present and a filename is provided at index 1
                this.isHtmlReport = true;
                this.reportFilename = arr[1];
                testIdIndex = 2; // Start reading test IDs from index 2
            } else {
                System.err.println("Option '-h' requires an HTML file name. Falling back to default report.");
            }
        }

        // Initialize Collections
        allTests = new ArrayList<>();
        allowedTestList = new ArrayList<>();
        testMap = new HashMap<>();

        // Populate allowedTestList
        for (int i = testIdIndex; i < arr.length; i++) {
            allowedTestList.add(arr[i]);
        }
    }

    @Override
    public void addTest(Test test, double rank) {

        // Done: What if we just want to quickly run all the tests without filtering? I divide it into two modes
        // Run All Mode: allowedTestList is empty.
        // Filter Mode: allowedTestList contains specific IDs.
        boolean isAllowed = allowedTestList.isEmpty() || allowedTestList.contains(test.getTestId());

        if (isAllowed) {
            RankedTest rt = new RankedTest(test, rank);
            allTests.add(rt); 
            testMap.put(test.getTestId(), rt);
        }
    }

    // Merge Sort Helper Methods for RankedTest
    /**
     * Main recursive method for Merge Sort
     */
    private void mergeSort(ArrayList<RankedTest> list, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            
            mergeSort(list, left, mid);
            mergeSort(list, mid + 1, right);
            
            merge(list, left, mid, right);
        }
    }

    /**
     * Merges two sorted sublists into one sorted list.
     */
    private void merge(ArrayList<RankedTest> list, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        ArrayList<RankedTest> L = new ArrayList<>(n1);
        ArrayList<RankedTest> R = new ArrayList<>(n2);
        
        for (int i = 0; i < n1; ++i)
            L.add(list.get(left + i));
        for (int j = 0; j < n2; ++j)
            R.add(list.get(mid + 1 + j));

        int i = 0;
        int j = 0;

        while (i < n1 && j < n2) {
            if (L.get(i).rank <= R.get(j).rank) {
                list.set(left, L.get(i));
                i++;
            } else {
                list.set(left, R.get(j));
                j++;
            }
            left++;
        }

        while (i < n1) {
            list.set(left, L.get(i));
            i++;
            left++;
        }

        while (j < n2) {
            list.set(left, R.get(j));
            j++;
            left++;
        }
    }

    @Override
    public void runTests() {

        ArrayList<RankedTest> testsToRun = new ArrayList<>();

        if (allowedTestList.isEmpty()) {
            // --- RUN ALL MODE (Sort by Rank) ---
            testsToRun.addAll(allTests);
            
            if (!testsToRun.isEmpty()) {
                // DECISION: Need a way to run the tests with a higher rank first (meaning lower value)
                mergeSort(testsToRun, 0, testsToRun.size() - 1);
            }
        } else {
            // --- FILTER MODE (Order by Command Line) ---
            // DECISION: Need a way to run specific tests only based on allowedTestList
            for (String id : allowedTestList) {
                RankedTest rt = testMap.get(id); 
                if (rt != null) {
                    testsToRun.add(rt);
                }
            }
        }

        // Run tests
        for (RankedTest rt : testsToRun) {
            Test t = rt.test;
            try {
                TestResult result = t.runTest();
                // DONE: Need to set test to test result
                result.setTest(t);
            }
            catch (Exception e) {
                TestResult exceptionResult = TestResult.createExceptionResult(e.getMessage());
                exceptionResult.setTest(t);
            }
        }
        createReport();
    }

    @Override
    public void createReport() {
        
        // Ensure the allTests is sorted if in "Run All" mode
        if (allowedTestList.isEmpty() && !allTests.isEmpty()) {
            mergeSort(allTests, 0, allTests.size() - 1);
        }

        // Instantiate the correct TestReporter based on report type
        TestReporter reporter;
        if (this.isHtmlReport) {
            // Instantiate the FileTestReporter with the filename for HTML output
            reporter = new FileTestReporter(this.reportFilename);
        } else {
            // Default to TerminalTestReporter
            reporter = new TerminalTestReporter();
        }

        //DONE: Create report will make 3 lists of passed, failed, exception results and pass them to the reporter to generate the report
        ArrayList<TestResult> passedTests = new ArrayList<>();
        ArrayList<TestResult> failedTests = new ArrayList<>();
        ArrayList<TestResult> exceptionTests = new ArrayList<>();

        // Determine the list to iterate over for the report
        ArrayList<RankedTest> testsForReport = new ArrayList<>();
        if (allowedTestList.isEmpty()) {
            testsForReport.addAll(allTests);
        } else {
             for (String id : allowedTestList) {
                RankedTest rt = testMap.get(id);
                if (rt != null) {
                    testsForReport.add(rt);
                }
            }
        }
        // Run through tests and categorize results
        for (RankedTest rt : testsForReport) {
            Test t = rt.test;
            try {
                TestResult result = t.runTest(); 
                result.setTest(t);
                if (result.isPassed()) {
                    passedTests.add(result);
                } else if (result.isFailed()) {
                    failedTests.add(result);
                } else if (result.isException()) {
                    exceptionTests.add(result);
                }
            } catch (Exception e) {
                TestResult exceptionResult = TestResult.createExceptionResult(e.getMessage());
                exceptionResult.setTest(t);
                exceptionTests.add(exceptionResult);
            }
        }
        reporter.generateReport(passedTests, failedTests, exceptionTests);
    } 
}
