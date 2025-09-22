package com.glassorbit.launcher.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.utils.PrivacyManager;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CalculatorActivity extends AppCompatActivity implements View.OnClickListener {
    
    private TextView displayText, historyText;
    private PrivacyManager privacyManager;
    
    private String currentNumber = "";
    private String operator = "";
    private String previousNumber = "";
    private boolean isNewOperation = true;
    private boolean isScientificMode = false;
    
    private List<String> calculationHistory;
    private DecimalFormat decimalFormat;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);
        
        setupSystemUI();
        initializeViews();
        setupButtons();
        
        privacyManager = new PrivacyManager(this);
        calculationHistory = new ArrayList<>();
        decimalFormat = new DecimalFormat("#.##########");
        
        updateDisplay();
    }
    
    private void setupSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController = 
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        windowInsetsController.setSystemBarsBehavior(
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }
    
    private void initializeViews() {
        displayText = findViewById(R.id.displayText);
        historyText = findViewById(R.id.historyText);
        
        findViewById(R.id.closeButton).setOnClickListener(v -> finish());
        findViewById(R.id.scientificToggle).setOnClickListener(v -> toggleScientificMode());
        findViewById(R.id.historyButton).setOnClickListener(v -> showHistory());
    }
    
    private void setupButtons() {
        // Number buttons
        findViewById(R.id.btn0).setOnClickListener(this);
        findViewById(R.id.btn1).setOnClickListener(this);
        findViewById(R.id.btn2).setOnClickListener(this);
        findViewById(R.id.btn3).setOnClickListener(this);
        findViewById(R.id.btn4).setOnClickListener(this);
        findViewById(R.id.btn5).setOnClickListener(this);
        findViewById(R.id.btn6).setOnClickListener(this);
        findViewById(R.id.btn7).setOnClickListener(this);
        findViewById(R.id.btn8).setOnClickListener(this);
        findViewById(R.id.btn9).setOnClickListener(this);
        
        // Operation buttons
        findViewById(R.id.btnAdd).setOnClickListener(this);
        findViewById(R.id.btnSubtract).setOnClickListener(this);
        findViewById(R.id.btnMultiply).setOnClickListener(this);
        findViewById(R.id.btnDivide).setOnClickListener(this);
        findViewById(R.id.btnEquals).setOnClickListener(this);
        
        // Function buttons
        findViewById(R.id.btnClear).setOnClickListener(this);
        findViewById(R.id.btnDelete).setOnClickListener(this);
        findViewById(R.id.btnDecimal).setOnClickListener(this);
        findViewById(R.id.btnPlusMinus).setOnClickListener(this);
        findViewById(R.id.btnPercent).setOnClickListener(this);
        
        // Scientific buttons (initially hidden)
        findViewById(R.id.btnSin).setOnClickListener(this);
        findViewById(R.id.btnCos).setOnClickListener(this);
        findViewById(R.id.btnTan).setOnClickListener(this);
        findViewById(R.id.btnLog).setOnClickListener(this);
        findViewById(R.id.btnLn).setOnClickListener(this);
        findViewById(R.id.btnSqrt).setOnClickListener(this);
        findViewById(R.id.btnPower).setOnClickListener(this);
        findViewById(R.id.btnFactorial).setOnClickListener(this);
        findViewById(R.id.btnPi).setOnClickListener(this);
        findViewById(R.id.btnE).setOnClickListener(this);
    }
    
    @Override
    public void onClick(View v) {
        int id = v.getId();
        
        if (id == R.id.btn0) numberPressed("0");
        else if (id == R.id.btn1) numberPressed("1");
        else if (id == R.id.btn2) numberPressed("2");
        else if (id == R.id.btn3) numberPressed("3");
        else if (id == R.id.btn4) numberPressed("4");
        else if (id == R.id.btn5) numberPressed("5");
        else if (id == R.id.btn6) numberPressed("6");
        else if (id == R.id.btn7) numberPressed("7");
        else if (id == R.id.btn8) numberPressed("8");
        else if (id == R.id.btn9) numberPressed("9");
        else if (id == R.id.btnDecimal) decimalPressed();
        else if (id == R.id.btnAdd) operatorPressed("+");
        else if (id == R.id.btnSubtract) operatorPressed("-");
        else if (id == R.id.btnMultiply) operatorPressed("×");
        else if (id == R.id.btnDivide) operatorPressed("÷");
        else if (id == R.id.btnEquals) equalsPressed();
        else if (id == R.id.btnClear) clearPressed();
        else if (id == R.id.btnDelete) deletePressed();
        else if (id == R.id.btnPlusMinus) plusMinusPressed();
        else if (id == R.id.btnPercent) percentPressed();
        else if (id == R.id.btnSin) scientificFunction("sin");
        else if (id == R.id.btnCos) scientificFunction("cos");
        else if (id == R.id.btnTan) scientificFunction("tan");
        else if (id == R.id.btnLog) scientificFunction("log");
        else if (id == R.id.btnLn) scientificFunction("ln");
        else if (id == R.id.btnSqrt) scientificFunction("√");
        else if (id == R.id.btnPower) operatorPressed("^");
        else if (id == R.id.btnFactorial) scientificFunction("!");
        else if (id == R.id.btnPi) constantPressed("π");
        else if (id == R.id.btnE) constantPressed("e");
        
        updateDisplay();
    }
    
    private void numberPressed(String number) {
        if (isNewOperation) {
            currentNumber = number;
            isNewOperation = false;
        } else {
            if (currentNumber.equals("0")) {
                currentNumber = number;
            } else {
                currentNumber += number;
            }
        }
    }
    
    private void decimalPressed() {
        if (isNewOperation) {
            currentNumber = "0.";
            isNewOperation = false;
        } else if (!currentNumber.contains(".")) {
            currentNumber += ".";
        }
    }
    
    private void operatorPressed(String op) {
        if (!operator.isEmpty() && !isNewOperation) {
            equalsPressed();
        }
        
        operator = op;
        previousNumber = currentNumber;
        isNewOperation = true;
    }
    
    private void equalsPressed() {
        if (operator.isEmpty() || previousNumber.isEmpty()) return;
        
        try {
            double prev = Double.parseDouble(previousNumber);
            double curr = Double.parseDouble(currentNumber);
            double result = 0;
            
            switch (operator) {
                case "+":
                    result = prev + curr;
                    break;
                case "-":
                    result = prev - curr;
                    break;
                case "×":
                    result = prev * curr;
                    break;
                case "÷":
                    if (curr != 0) {
                        result = prev / curr;
                    } else {
                        displayText.setText("Error");
                        return;
                    }
                    break;
                case "^":
                    result = Math.pow(prev, curr);
                    break;
            }
            
            String calculation = previousNumber + " " + operator + " " + currentNumber + " = " + decimalFormat.format(result);
            calculationHistory.add(calculation);
            
            currentNumber = decimalFormat.format(result);
            operator = "";
            previousNumber = "";
            isNewOperation = true;
            
        } catch (NumberFormatException e) {
            displayText.setText("Error");
        }
    }
    
    private void clearPressed() {
        currentNumber = "0";
        operator = "";
        previousNumber = "";
        isNewOperation = true;
        historyText.setText("");
    }
    
    private void deletePressed() {
        if (!currentNumber.isEmpty() && !isNewOperation) {
            if (currentNumber.length() == 1) {
                currentNumber = "0";
            } else {
                currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
            }
        }
    }
    
    private void plusMinusPressed() {
        if (!currentNumber.isEmpty() && !currentNumber.equals("0")) {
            if (currentNumber.startsWith("-")) {
                currentNumber = currentNumber.substring(1);
            } else {
                currentNumber = "-" + currentNumber;
            }
        }
    }
    
    private void percentPressed() {
        try {
            double value = Double.parseDouble(currentNumber);
            value = value / 100;
            currentNumber = decimalFormat.format(value);
        } catch (NumberFormatException e) {
            displayText.setText("Error");
        }
    }
    
    private void scientificFunction(String function) {
        try {
            double value = Double.parseDouble(currentNumber);
            double result = 0;
            
            switch (function) {
                case "sin":
                    result = Math.sin(Math.toRadians(value));
                    break;
                case "cos":
                    result = Math.cos(Math.toRadians(value));
                    break;
                case "tan":
                    result = Math.tan(Math.toRadians(value));
                    break;
                case "log":
                    result = Math.log10(value);
                    break;
                case "ln":
                    result = Math.log(value);
                    break;
                case "√":
                    result = Math.sqrt(value);
                    break;
                case "!":
                    result = factorial((int) value);
                    break;
            }
            
            String calculation = function + "(" + currentNumber + ") = " + decimalFormat.format(result);
            calculationHistory.add(calculation);
            
            currentNumber = decimalFormat.format(result);
            isNewOperation = true;
            
        } catch (Exception e) {
            displayText.setText("Error");
        }
    }
    
    private void constantPressed(String constant) {
        switch (constant) {
            case "π":
                currentNumber = decimalFormat.format(Math.PI);
                break;
            case "e":
                currentNumber = decimalFormat.format(Math.E);
                break;
        }
        isNewOperation = true;
    }
    
    private double factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("Factorial of negative number");
        if (n == 0 || n == 1) return 1;
        
        double result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
    
    private void updateDisplay() {
        if (currentNumber.isEmpty()) {
            displayText.setText("0");
        } else {
            displayText.setText(currentNumber);
        }
        
        // Update history display
        if (!operator.isEmpty() && !previousNumber.isEmpty()) {
            historyText.setText(previousNumber + " " + operator);
        }
    }
    
    private void toggleScientificMode() {
        isScientificMode = !isScientificMode;
        
        View scientificPanel = findViewById(R.id.scientificPanel);
        scientificPanel.setVisibility(isScientificMode ? View.VISIBLE : View.GONE);
        
        Button toggleButton = findViewById(R.id.scientificToggle);
        toggleButton.setText(isScientificMode ? "Basic" : "Scientific");
    }
    
    private void showHistory() {
        if (calculationHistory.isEmpty()) {
            historyText.setText("No history");
            return;
        }
        
        StringBuilder history = new StringBuilder();
        for (int i = calculationHistory.size() - 1; i >= Math.max(0, calculationHistory.size() - 5); i--) {
            history.append(calculationHistory.get(i)).append("\n");
        }
        
        // Show history in a dialog or update history text
        historyText.setText(history.toString().trim());
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Save calculation history to encrypted preferences
        if (privacyManager != null && !calculationHistory.isEmpty()) {
            // Could implement history saving here
        }
    }
}