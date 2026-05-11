package com.example.task1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Stack;

public class CalculatorActivity extends AppCompatActivity {

    private TextView display;
    private StringBuilder expression = new StringBuilder();
    private static ArrayList<String> historyList = new ArrayList<>();
    private boolean isResultDisplayed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        display = findViewById(R.id.display);

        setNumericListeners();
        setOperatorListeners();
        setSpecialListeners();
    }

    private void setNumericListeners() {
        int[] numericButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        View.OnClickListener listener = v -> {
            if (isResultDisplayed) {
                expression.setLength(0);
                isResultDisplayed = false;
            }
            Button b = (Button) v;
            expression.append(b.getText().toString());
            updateDisplay(expression.toString());
        };

        for (int id : numericButtons) findViewById(id).setOnClickListener(listener);
    }

    private void setOperatorListeners() {
        int[] operators = {R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv, R.id.btnPow};
        View.OnClickListener listener = v -> {
            if (isResultDisplayed) {
                isResultDisplayed = false;
            }
            Button b = (Button) v;
            String op = b.getText().toString();
            
            if (expression.length() > 0) {
                char last = expression.charAt(expression.length() - 1);
                if ("+-*/^".indexOf(last) != -1) {
                    expression.setLength(expression.length() - 1);
                }
                expression.append(op);
                updateDisplay(expression.toString());
            } else if (op.equals("-")) {
                expression.append(op);
                updateDisplay(expression.toString());
            }
        };
        for (int id : operators) findViewById(id).setOnClickListener(listener);
    }

    private void setSpecialListeners() {
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            expression.setLength(0);
            updateDisplay("0");
            isResultDisplayed = false;
        });

        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            if (expression.length() == 0) return;
            try {
                String expStr = expression.toString();
                double result = evaluate(expStr);
                String resultStr = formatResult(result);
                historyList.add(expStr + " = " + resultStr);
                expression.setLength(0);
                expression.append(resultStr);
                updateDisplay(resultStr);
                isResultDisplayed = true;
            } catch (ArithmeticException e) {
                updateDisplay("Error");
                expression.setLength(0);
            } catch (Exception e) {
                updateDisplay("Error");
                expression.setLength(0);
            }
        });

        findViewById(R.id.btnHistory).setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoryActivity.class);
            intent.putStringArrayListExtra("history", historyList);
            startActivity(intent);
        });

        View.OnClickListener baseListener = v -> {
            try {
                String currentText = display.getText().toString();
                if (currentText.equals("Error") || currentText.isEmpty()) return;
                
                double val;
                if (isResultDisplayed) {
                    val = Double.parseDouble(currentText);
                } else {
                    val = evaluate(expression.toString());
                }
                
                long longVal = (long) val;
                int id = v.getId();
                if (id == R.id.btnBin) updateDisplay(Long.toBinaryString(longVal));
                else if (id == R.id.btnOct) updateDisplay(Long.toOctalString(longVal));
                else if (id == R.id.btnHex) updateDisplay(Long.toHexString(longVal).toUpperCase());
            } catch (Exception e) {
                Toast.makeText(this, "Integer result required", Toast.LENGTH_SHORT).show();
            }
        };

        findViewById(R.id.btnBin).setOnClickListener(baseListener);
        findViewById(R.id.btnOct).setOnClickListener(baseListener);
        findViewById(R.id.btnHex).setOnClickListener(baseListener);
    }

    private void updateDisplay(String text) {
        display.setText(text);
    }

    private String formatResult(double d) {
        if (d == (long) d) return String.format("%d", (long) d);
        return String.valueOf(d);
    }

    private double evaluate(String expression) {
        Stack<Double> values = new Stack<>();
        Stack<Character> ops = new Stack<>();
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    sb.append(expression.charAt(i++));
                }
                values.push(Double.parseDouble(sb.toString()));
                i--;
            } else if ("+-*/^".indexOf(c) != -1) {
                if (c == '-' && (i == 0 || "+-*/^".indexOf(expression.charAt(i - 1)) != -1)) {
                    StringBuilder sb = new StringBuilder("-");
                    i++;
                    while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                        sb.append(expression.charAt(i++));
                    }
                    values.push(Double.parseDouble(sb.toString()));
                    i--;
                } else {
                    while (!ops.empty() && hasPrecedence(c, ops.peek())) {
                        values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                    }
                    ops.push(c);
                }
            }
        }
        while (!ops.empty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }
        return values.pop();
    }

    private boolean hasPrecedence(char op1, char op2) {
        if (op1 == '^' && op2 != '^') return false;
        if ((op1 == '*' || op1 == '/') && (op2 == '+' || op2 == '-')) return false;
        return true;
    }

    private double applyOp(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': if (b == 0) throw new ArithmeticException(); return a / b;
            case '^': return Math.pow(a, b);
        }
        return 0;
    }
}
