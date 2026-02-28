import java.util.HashMap;
import java.util.Set;
import java.util.Stack;
import java.util.TreeSet;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;

/*
 *  Note: the indentation and placment of {'s and }'s is somewhat
 * of a mess in this file.  That is on purpose to give you (the student)
 * a chance to see what it's like working in code that has arbitrary
 * and inconsistent style.  I encourage you to clean it up for your 
 * submission (and sanity!).
 * 
 * /

/**
 * A class representing an abstract arithmetic expression
 */
public abstract class Expression
{
   /**
    * Creates a tree from an expression in postfix notation
    * @param postfix an array of Strings representing a postfix arithmetic expression
    * @return a new Expression that represents postfix
    */
   public static Expression expressionFromPostfix(String[] postfix)
   {
      Stack<Expression> stack = new Stack<>();
      for (String token : postfix) {
         if (token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/")) {
            Expression right = stack.pop();
            Expression left = stack.pop();
            OperatorExpression newExpression = null;

            switch (token) {
               case "+":
                  newExpression = new SumExpression(left, right);
                  break;
               case "-":
                  newExpression = new DifferenceExpression(left, right);
                  break;
               case "*":
                  newExpression = new ProductExpression(left, right);
                  break;
               case "/":
                  newExpression = new QuotientExpression(left, right);
                  break;
               }
               stack.push(newExpression);
            }  else {
               try {
                  int value = Integer.parseInt(token);
                  stack.push(new IntegerOperand(value));
               } catch (NumberFormatException e) {
                  stack.push(new VariableOperand(token));
            }
         }
      }
      return stack.pop();
   }

   /**
    * @return a String that represents this expression in prefix notation.
    */
   public abstract String toPrefix();

   /**
    * @return a String that represents this expression in infix notation.
    */  
   public abstract String toInfix();

   /**
    * @return a String that represents this expression in postfix notation.
    */  
   public abstract String toPostfix();

   /**
    * @return a String that represents the expression in infix notation
    */
   @Override
   public String toString()
   {
      return toInfix();
   }
   
   /**
    * @return a new Expression mathematically equivalent to this one, but simplified.
    */  
   public abstract Expression simplify();

   /**
    * Evaluates the expression given assignments of values to variables.
    * @param assignments a HashMap from Strings (variable names) to Integers (values).
    * @return the result of evaluating the expression with the given variable assignments
    */
   public abstract int evaluate(HashMap<String, Integer> assignments);

   /**
    * @return a Set of the variables contained in this expression
    */
   public abstract Set<String> getVariables();

   @Override
   public abstract boolean equals(Object obj);

   /**
    * Prints the expression as a tree in DOT format for visualization
    * @param filename the name of the output file
    */
   public void drawExpression(String filename) throws IOException
   {
      BufferedWriter bw = null;
      FileWriter fw = new FileWriter(filename);
      bw = new BufferedWriter(fw);
      
      bw.write("graph Expression {\n");
      
      drawExprHelper(bw);
      
      bw.write("}\n");
      
      bw.close();
      fw.close();     
   }

   /**
    * Recursively prints the vertices and edges of the expression tree for visualization
    * @param bw the BufferedWriter to write to
    */
   protected abstract void drawExprHelper(BufferedWriter bw) throws IOException;
}

/**
 * A class representing an abstract operand
 */
abstract class Operand extends Expression
{  
   protected abstract String getToken();
   /**
    * @return a String that represents this expression in prefix notation.
    */
   public String toPrefix()
   {
      return getToken();
   }

   /**
    * @return a String that represents this expression in postfix notation.
    */
   public String toPostfix()
   {
      return getToken();
   }   

   /**
    * @return a String that represents this expression in infix notation.
    */
   public String toInfix()
   {
      return getToken();
   }
}

/**
 * A class representing an expression containing only a single integer value
 */
class IntegerOperand extends Operand
{
   protected int operand;

   /**
    * Create the expression
    * @param operand the integer value this expression represents
    */
   public IntegerOperand(int operand)
   {
      this.operand = operand;
   }

   /**
    * @return a string representing the operand
    */
   protected String getToken()
   {
      return String.valueOf(this.operand);
   }

   /**
    * @return a new Expression mathematically equivalent to this one, but simplified.
    */  
   public Expression simplify()
   {
      return this;
   }   

   /**
    * Evaluates the expression given assignments of values to variables.
    * @param assignments a HashMap from Strings (variable names) to Integers (values).
    * @return the result of evaluating the expression with the given variable assignments
    */
   public int evaluate(HashMap<String, Integer> assignments)
   {
      return this.operand;
   }

   /**
    * @return a Set of the variables contained in this expression
    */
   public Set<String> getVariables()
   {
      //////REPLACE WITH YOUR CODE
      return new TreeSet<String>();
   }

   /**
    * @param obj and Object to compare to
    * @return true if obj is a logically equivalent Expression 
    */
   @Override
   public boolean equals(Object obj)
   {
      if (obj == null || getClass() != obj.getClass()) {
         return false;
      }
      IntegerOperand other = (IntegerOperand) obj;
      return this.operand == other.operand;
   }   

   /**
    * Recursively prints the vertices and edges of the expression tree for visualization
    * @param bw the BufferedWriter to write to
    */
   protected void drawExprHelper(BufferedWriter bw) throws IOException
   {
      bw.write("\tnode"+hashCode()+"[label="+operand+"];\n");
   }
}

/**
 * A class representing an expression containing only a single variable
 */
class VariableOperand extends Operand
{
   protected String variable;

   /**
    * Create the expression
    * @param variable the variable name contained with this expression
    */
   public VariableOperand(String variable)
   {
      this.variable = variable;
   }

   /**
    * @return a string representing the operand
    */
   protected String getToken()
   {
      return this.variable;
   }
 
   /**
    * @return a new Expression mathematically equivalent to this one, but simplified.
    */  
   public Expression simplify()
   {
      return this;
   }   

   /**
    * Evaluates the expression given assignments of values to variables.
    * @param assignments a HashMap from Strings (variable names) to Integers (values).
    * @return the result of evaluating the expression with the given variable assignments
    */
   public int evaluate(HashMap<String, Integer> assignments)
   {
      return assignments.get(this.variable);
   }

   /**
    * @return a Set of the variables contained in this expression
    */
   public Set<String> getVariables()
   {
      Set<String> var = new TreeSet<String>();
      var.add(this.variable);
      return var;
   }

   /**
    * @param obj and Object to compare to
    * @return true if obj is a logically equivalent Expression 
    */
   @Override
   public boolean equals(Object obj)
   {
      if (obj == null || getClass() != obj.getClass()) {
         return false;
      }
      VariableOperand other = (VariableOperand) obj;
      return this.variable.equals(other.variable);
   }   

   /**
    * Recursively prints the vertices and edges of the expression tree for visualization
    * @param bw the BufferedWriter to write to
    */
   protected void drawExprHelper(BufferedWriter bw) throws IOException
   {
      bw.write("\tnode"+hashCode()+"[label="+variable+"];\n");
   }   
}

/**
 * A class representing an expression involving an operator
 */
abstract class OperatorExpression extends Expression
{
   protected Expression left;
   protected Expression right;

   /**
    * Create the expression
    * @param left the expression representing the left operand
    * @param right the expression representing the right operand
    */
   public OperatorExpression(Expression left, Expression right)
   {
      this.left = left;
      this.right = right;
   }

   /**
    * @return a string representing the operator
    */
   protected abstract String getOperator();     

   /**
    * @return a String that represents this expression in infix notation.
    */
   protected abstract Expression simplifyOperator(Expression simpleLeft, Expression simpleRight);

   /**
    * @return a String that represents this expression in postfix notation.
    */
   public String toPrefix()
   {
      return getOperator() + " " + left.toPrefix() + " " + right.toPrefix();
   }

   /**
    * @return a String that represents this expression in postfix notation.
    */  
   public String toPostfix()
   {
      return left.toPostfix() + " " + right.toPostfix() + " "+ getOperator();
   }

   /**
    * @return a Set of the variables contained in this expression
    */
   public Set<String> getVariables()
   {
      Set<String> var = left.getVariables();
      var.addAll(right.getVariables());
      return var;
   }

   /**
    * @param obj and Object to compare to
    * @return true if obj is a logically equivalent Expression 
    */
   @Override
   public boolean equals(Object obj)
   {
      if (obj == null || getClass() != obj.getClass()) {
         return false;
      }
      OperatorExpression other = (OperatorExpression) obj;
      return this.left.equals(other.left) && this.right.equals(other.right);
   }

   /**
    * @return a new simplified Expression
    */
   public Expression simplify()
   {
      Expression simpleLeft = left.simplify();
      Expression simpleRight = right.simplify();
      
      boolean leftInt = simpleLeft instanceof IntegerOperand;
      boolean rightInt = simpleRight instanceof IntegerOperand;

      if (leftInt && rightInt) {
         int result = this.evaluate(new HashMap<String, Integer>());
         return new IntegerOperand(result);
      } 
      return simplifyOperator(simpleLeft, simpleRight);
   }   
   
   /**
    * Recursively prints the vertices and edges of the expression tree for visualization
    * @param bw the BufferedWriter to write to
    */
   protected void drawExprHelper(BufferedWriter bw) throws IOException
   {
      String rootID = "\tnode"+hashCode();
      bw.write(rootID+"[label=\""+getOperator()+"\"];\n");

      bw.write(rootID + " -- node" + left.hashCode() + ";\n");
      bw.write(rootID + " -- node" + right.hashCode() + ";\n");
      left.drawExprHelper(bw);
      right.drawExprHelper(bw);
   }   
}

/**
 * A class representing an expression involving an sum
 */
class SumExpression extends OperatorExpression
{
   /**
    * Create the expression
    * @param left the expression representing the left operand
    * @param right the expression representing the right operand
    */
   public SumExpression(Expression left, Expression right)
   {
      super(left, right);
   }

   /**
    * @return a string representing the operand
    */
   protected String getOperator()
   {
      return "+";
   }

   /**
    * @return a String that represents the expression in infix notation
    */
   public String toInfix()
   {
      return "(" + left.toInfix() + getOperator() + right.toInfix() + ")";
   }

   /**
    * @return a new simplified Expression
    */
   protected Expression simplifyOperator(Expression simpleLeft, Expression simpleRight) {
      if (simpleRight instanceof IntegerOperand && ((IntegerOperand) simpleRight).operand == 0) {
         return simpleLeft;
      }
      if (simpleLeft instanceof IntegerOperand && ((IntegerOperand) simpleLeft).operand == 0) {
         return simpleRight;
      }
      return new SumExpression(simpleLeft, simpleRight);
   }

   /**
    * Evaluates the expression given assignments of values to variables.
    * @param assignments a HashMap from Strings (variable names) to Integers (values).
    * @return the result of evaluating the expression with the given variable assignments
    */
   public int evaluate(HashMap<String, Integer> assignments)
   {
      return left.evaluate(assignments) + right.evaluate(assignments);
   }

   /**
    * @param obj and Object to compare to
    * @return true if obj is a logically equivalent Expression 
    */
   @Override
   public boolean equals(Object obj)
   {
      if (obj == null || getClass() != obj.getClass()) {
         return false;
      }
      
      SumExpression other = (SumExpression) obj;
      
      boolean check = this.left.equals(other.left) && this.right.equals(other.right);
      if (check) return true;
      
      // Check 2: Commutativity (A + B) == (B + A)
      boolean check2 = this.left.equals(other.right) && this.right.equals(other.left);
      return check2;
   }   
}

/**
 * A class representing an expression involving an differnce
 */
class DifferenceExpression extends OperatorExpression
{
   /**
    * Create the expression
    * @param left the expression representing the left operand
    * @param right the expression representing the right operand
    */
   public DifferenceExpression(Expression left, Expression right)
   {
      super(left, right);
   }

   /**
    * @return a string representing the operand
    */
   protected String getOperator()
   {
      return "-";
   } 

   /**
    * @return a String that represents the expression in infix notation
    */
   public String toInfix()
   {
      return "(" + left.toInfix() + getOperator() + right.toInfix() + ")";    
   }

   /**
    * @return a new simplified Expression
    */
   protected Expression simplifyOperator(Expression simpleLeft, Expression simpleRight) {
      if (simpleRight instanceof IntegerOperand && ((IntegerOperand) simpleRight).operand == 0) {
         return simpleLeft;
      }
      if (simpleLeft.equals(simpleRight)) {
         return new IntegerOperand(0);
      }
      return new DifferenceExpression(simpleLeft, simpleRight);
   }

   /**
    * Evaluates the expression given assignments of values to variables.
    * @param assignments a HashMap from Strings (variable names) to Integers (values).
    * @return the result of evaluating the expression with the given variable assignments
    */
   public int evaluate(HashMap<String, Integer> assignments)
   {
      return left.evaluate(assignments) - right.evaluate(assignments);
   }     
}

/**
 * A class representing an expression involving a product
 */
class ProductExpression extends OperatorExpression
{
   /**
    * Create the expression
    * @param left the expression representing the left operand
    * @param right the expression representing the right operand
    */
   public ProductExpression(Expression left, Expression right)
   {
      super(left, right);
   }

   /**
    * @return a string representing the operand
    */
   protected String getOperator()
   {
      return "*";
   }

   /**
    * @return a String that represents the expression in infix notation
    */
   public String toInfix()
   {
      return "(" + left.toInfix() + getOperator() + right.toInfix() + ")";
   } 

   /**
    * @return a new simplified Expression
    */
   protected Expression simplifyOperator(Expression simpleLeft, Expression simpleRight) {
      if (simpleLeft instanceof IntegerOperand && ((IntegerOperand) simpleLeft).operand == 0) {
         return new IntegerOperand(0);
      }
      if (simpleRight instanceof IntegerOperand && ((IntegerOperand) simpleRight).operand == 0) {
         return new IntegerOperand(0);
      }
      if (simpleRight instanceof IntegerOperand && ((IntegerOperand)simpleRight).operand == 1) {
         return simpleLeft;
      }
      if (simpleLeft instanceof IntegerOperand && ((IntegerOperand)simpleLeft).operand == 1) {
         return simpleRight;
      }
      return new ProductExpression(simpleLeft, simpleRight);
   }

   /**
    * Evaluates the expression given assignments of values to variables.
    * @param assignments a HashMap from Strings (variable names) to Integers (values).
    * @return the result of evaluating the expression with the given variable assignments
    */
   public int evaluate(HashMap<String, Integer> assignments)
   {
      return left.evaluate(assignments) * right.evaluate(assignments);
   }

   /**
    * @param obj and Object to compare to
    * @return true if obj is a logically equivalent Expression 
    */
   @Override
   public boolean equals(Object obj)
   {
     if (obj == null || getClass() != obj.getClass()) {
         return false;
      }
      
      ProductExpression other = (ProductExpression) obj;
      
      boolean check = this.left.equals(other.left) && this.right.equals(other.right);
      if (check) return true;
      
      boolean check2 = this.left.equals(other.right) && this.right.equals(other.left);
      return check2;
   }   
}

/**
 * A class representing an expression involving a division
 */
class QuotientExpression extends OperatorExpression
{
   /**
    * Create the expression
    * @param left the expression representing the left operand
    * @param right the expression representing the right operand
    */
   public QuotientExpression(Expression left, Expression right)
   {
      super(left, right);
   }

   /**
    * @return a string representing the operand
    */
   protected String getOperator()
   {
      return "/";
   }

   /**
    * @return a String that represents the expression in infix notation
    */
   public String toInfix()
   {
      return "(" + left.toInfix() + getOperator() + right.toInfix() + ")";
   }

   /**
    * @return a new simplified Expression
    */
   protected Expression simplifyOperator(Expression simpleLeft, Expression simpleRight) {
      if (simpleRight instanceof IntegerOperand && ((IntegerOperand) simpleRight).operand == 1) {
         return simpleLeft;
      }
      if (simpleLeft.equals(simpleRight)) {
         return new IntegerOperand(1);
      }
      if (simpleLeft instanceof IntegerOperand && ((IntegerOperand)simpleLeft).operand == 0) {
         return new IntegerOperand(0);
      }
      return new QuotientExpression(simpleLeft, simpleRight);
   }

   /**
    * Evaluates the expression given assignments of values to variables.
    * @param assignments a HashMap from Strings (variable names) to Integers (values).
    * @return the numerica result of evaluating the expression with the given variable assignments
    */
   public int evaluate(HashMap<String, Integer> assignments)
   {
      return left.evaluate(assignments) / right.evaluate(assignments);
   }    
}
