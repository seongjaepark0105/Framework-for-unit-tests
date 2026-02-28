import test.Test;
import test.TestController;
import test.TestControllerImpl;
import test.TestResult;

import java.util.HashMap;

/**
 * A test suite specifically designed to validate the functionality of the
 * Expression homework classes
 *
 */
public class HomeworkExpressionTest {
    
    public static void main(String[] args) {
        
        TestController tc = new TestControllerImpl(args);

        // HashMap for variable assignments in evaluation tests
        HashMap<String, Integer> assignments = new HashMap<>();
        assignments.put("x", 5);
        assignments.put("y", 10);
        assignments.put("z", 2);

        // 1. Parsing and Notation Tests (Rank 1.0)

        // Test expression: (5 * x) + (y - 2)
        // Postfix: 5 x * y 2 - +
        Test testParsing = new Test("CheckParsingInfix") {
            @Override
            public TestResult runTest() {
                String[] postfix = {"5", "x", "*", "y", "2", "-", "+"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                String expectedInfix = "((5*x)+(y-2))"; // Assuming parentheses are standard
                if (expr.toInfix().equals(expectedInfix)) {
                    return TestResult.createPassedResult("Infix conversion correct: " + expr.toInfix());
                } else {
                    return TestResult.createFailedResult("Expected: " + expectedInfix + ", Got: " + expr.toInfix());
                }
            }
        };
        tc.addTest(testParsing, 1.0);

        // 2. Evaluation Tests (Rank 2.0 - 2.2)

        // Test 2.0: Basic evaluation (10 - 5) / 5 = 1
        Test testBasicEvaluation = new Test("CheckBasicEvaluation") {
            @Override
            public TestResult runTest() {
                // Postfix: 10 5 - 5 /
                String[] postfix = {"10", "5", "-", "5", "/"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                int result = expr.evaluate(new HashMap<>());
                if (result == 1) {
                    return TestResult.createPassedResult("Evaluated correctly to 1.");
                } else {
                    return TestResult.createFailedResult("Expected 1, got " + result);
                }
            }
        };
        tc.addTest(testBasicEvaluation, 2.0);

        // Test 2.1: Complex variable evaluation (5 * x) + (y - z) -> (5 * 5) + (10 - 2) = 25 + 8 = 33
        Test testVariableEvaluation = new Test("CheckVariableEvaluation") {
            @Override
            public TestResult runTest() {
                // Postfix: 5 x * y z - +
                String[] postfix = {"5", "x", "*", "y", "z", "-", "+"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                int result = expr.evaluate(assignments);
                if (result == 33) {
                    return TestResult.createPassedResult("Evaluated correctly to 33.");
                } else {
                    return TestResult.createFailedResult("Expected 33, got " + result);
                }
            }
        };
        tc.addTest(testVariableEvaluation, 2.1);
        
        // Test 2.2: Negative result evaluation (1 - 5) * 2 = -8
        Test testNegativeEvaluation = new Test("CheckNegativeEvaluation") {
            @Override
            public TestResult runTest() {
                // Postfix: 1 5 - 2 *
                String[] postfix = {"1", "5", "-", "2", "*"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                int result = expr.evaluate(new HashMap<>());
                if (result == -8) {
                    return TestResult.createPassedResult("Evaluated correctly to -8.");
                } else {
                    return TestResult.createFailedResult("Expected -8, got " + result);
                }
            }
        };
        tc.addTest(testNegativeEvaluation, 2.2);

        // 3. Simplification Tests (Rank 3.0 - 3.4)

        // Test 3.0: Simplification rule: A + 0 -> A (Test with variable)
        Test testSimplifyZeroSum = new Test("SimplifyZeroSum") {
            @Override
            public TestResult runTest() {
                // Postfix: x 0 +
                String[] postfix = {"x", "0", "+"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                Expression simple = expr.simplify();
                
                // Simplified expression should be a VariableOperand containing 'x'
                if (simple.toInfix().equals("x")) {
                    return TestResult.createPassedResult("x + 0 simplified to x.");
                } else {
                    return TestResult.createFailedResult("Expected 'x', Got: " + simple.toInfix());
                }
            }
        };
        tc.addTest(testSimplifyZeroSum, 3.0);

        // Test 3.1: Simplification rule: 1 * A -> A (Test with variable)
        Test testSimplifyOneProduct = new Test("SimplifyOneProduct") {
            @Override
            public TestResult runTest() {
                // Postfix: 1 y *
                String[] postfix = {"1", "y", "*"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                Expression simple = expr.simplify();

                if (simple.toInfix().equals("y")) {
                    return TestResult.createPassedResult("1 * y simplified to y.");
                } else {
                    return TestResult.createFailedResult("Expected 'y', Got: " + simple.toInfix());
                }
            }
        };
        tc.addTest(testSimplifyOneProduct, 3.1);

        // Test 3.2: Simplification rule: A / A -> 1 (Test with complex sub-expression)
        Test testSimplifyIdentityQuotient = new Test("SimplifyIdentityQuotient") {
            @Override
            public TestResult runTest() {
                // Expression: ((5 * x) + y) / ((5 * x) + y)
                // Postfix: 5 x * y + 5 x * y + /
                String[] postfix = {"5", "x", "*", "y", "+", "5", "x", "*", "y", "+", "/"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                Expression simple = expr.simplify();

                // Simplified expression should be IntegerOperand with value 1
                if (simple.toInfix().equals("1")) {
                    return TestResult.createPassedResult("A / A simplified to 1.");
                } else {
                    return TestResult.createFailedResult("Expected '1', Got: " + simple.toInfix());
                }
            }
        };
        tc.addTest(testSimplifyIdentityQuotient, 3.2);

        // Test 3.3: Simplification rule: 0 / A -> 0 (Test with constant)
        Test testSimplifyZeroQuotient = new Test("SimplifyZeroQuotient") {
            @Override
            public TestResult runTest() {
                // Postfix: 0 5 /
                String[] postfix = {"0", "5", "/"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                Expression simple = expr.simplify();

                // Simplified expression should be IntegerOperand with value 0
                if (simple.toInfix().equals("0")) {
                    return TestResult.createPassedResult("0 / A simplified to 0.");
                } else {
                    return TestResult.createFailedResult("Expected '0', Got: " + simple.toInfix());
                }
            }
        };
        tc.addTest(testSimplifyZeroQuotient, 3.3);

        // Test 3.4: Simplification rule: Constant Arithmetic (4 + 6) * 2 -> 20
        Test testSimplifyConstants = new Test("SimplifyConstants") {
            @Override
            public TestResult runTest() {
                // Postfix: 4 6 + 2 *
                String[] postfix = {"4", "6", "+", "2", "*"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                Expression simple = expr.simplify();

                // Simplified expression should be IntegerOperand with value 20
                if (simple.toInfix().equals("20")) {
                    return TestResult.createPassedResult("(4+6)*2 simplified to 20.");
                } else {
                    return TestResult.createFailedResult("Expected '20', Got: " + simple.toInfix());
                }
            }
        };
        tc.addTest(testSimplifyConstants, 3.4);

        // 4. Exception Tests (Rank 4.0 - 4.1)
        
        // Test 4.0: Anticipated exception: Division by Zero (2 / 0)
        Test testDivisionByZero = new Test("AnticipatedDivByZero") {
            @Override
            public TestResult runTest() {
                // Postfix: 2 0 /
                String[] postfix = {"2", "0", "/"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                
                try {
                    // Try to evaluate
                    expr.evaluate(new HashMap<>());
                    
                    // Should not reach here
                    return TestResult.createFailedResult("Division by zero failed to throw ArithmeticException.");
                } catch (ArithmeticException e) {
                    // Correctly caught the anticipated exception
                    return TestResult.createPassedResult("Correctly threw ArithmeticException for division by zero.");
                } catch (Exception e) {
                    // Caught the wrong type of exception
                     return TestResult.createFailedResult("Threw wrong exception type: " + e.getClass().getSimpleName());
                }
            }
        };
        tc.addTest(testDivisionByZero, 4.0);

        // Test 4.1: Exception caused by unassigned variable in strict evaluation
        // This assumes evaluate() throws a RuntimeException/IllegalStateException if a variable is not found in the assignments map.
        Test testUnassignedVariable = new Test("UnassignedVariableException") {
            @Override
            public TestResult runTest() {
                // Postfix: x y + (where 'x' is not in the map)
                String[] postfix = {"x", "y", "+"};
                Expression expr = Expression.expressionFromPostfix(postfix);
                
                HashMap<String, Integer> partialAssignments = new HashMap<>();
                partialAssignments.put("y", 10); // 'x' is unassigned
                
                try {
                    expr.evaluate(partialAssignments);
                    return TestResult.createFailedResult("Failed to throw exception for unassigned variable 'x'.");
                } catch (RuntimeException e) {
                    // Catch the exception (RuntimeException is broad, but common for such errors)
                    return TestResult.createPassedResult("Correctly caught exception for unassigned variable.");
                } catch (Exception e) {
                    // Catch unexpected exceptions
                    return TestResult.createFailedResult("Caught unexpected exception type: " + e.getClass().getSimpleName());
                }
            }
        };
        tc.addTest(testUnassignedVariable, 4.1);

        // Run All Tests 
        tc.runTests();
    }
}
