package greenwich.comp1786.logbook1;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView inputDisplay, result;
    private String currentInput = "";
    private String operator = "";
    private double firstNumber = 0;
    private boolean isNewCalculation = true;
    private boolean hasDecimal = false;
    private boolean isError = false;
    private DecimalFormat decimalFormat;

    // Constants for input validation
    private static final int MAX_DIGITS = 15;
    private static final int MAX_DECIMAL_PLACES = 10;
    private static final double MAX_VALUE = 9.999999999E14;
    private static final double MIN_VALUE = -9.999999999E14;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize decimal formatter
        decimalFormat = new DecimalFormat("#.##########");

        // Initialize displays
        inputDisplay = findViewById(R.id.inputDisplay);
        result = findViewById(R.id.result);

        // Set click listeners for all buttons
        setupButtonListeners();
    }

    private void setupButtonListeners() {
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

        // Operator buttons
        findViewById(R.id.btnAdd).setOnClickListener(this);
        findViewById(R.id.btnSub).setOnClickListener(this);
        findViewById(R.id.btnMul).setOnClickListener(this);
        findViewById(R.id.btnDiv).setOnClickListener(this);

        // Special buttons
        findViewById(R.id.btnEquals).setOnClickListener(this);
        findViewById(R.id.btnClear).setOnClickListener(this);
        findViewById(R.id.btnBackspace).setOnClickListener(this);
        findViewById(R.id.btnDecimal).setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        // Clear error state if user starts new input
        if (isError && v.getId() != R.id.btnClear) {
            clearAll();
            isError = false;
        }

        Button button = (Button) v;
        String buttonText = button.getText().toString();
        int id = v.getId();

        if (id == R.id.btnClear) {
            clearAll();
        } else if (id == R.id.btnBackspace) {
            backspace();
        } else if (id == R.id.btnEquals) {
            calculateResult();
        } else if (id == R.id.btnAdd || id == R.id.btnSub || id == R.id.btnMul || id == R.id.btnDiv) {
            setOperator(buttonText);
        } else if (id == R.id.btnDecimal) {
            addDecimal();
        } else {
            // Number buttons
            addNumber(buttonText);
        }
    }

    private void addNumber(String number) {
        // Input validation checks
        if (!validateNumberInput(number)) {
            return;
        }

        if (isNewCalculation) {
            currentInput = "";
            isNewCalculation = false;
        }

        if (currentInput.equals("0") && !number.equals("0")) {
            currentInput = number;
        } else if (!currentInput.equals("0")) {
            currentInput += number;
        }

        updateDisplay();
    }

    private boolean validateNumberInput(String number) {
        // Check if adding this digit would exceed maximum length
        String testInput = currentInput;
        if (isNewCalculation) {
            testInput = "";
        }

        if (testInput.equals("0") && !number.equals("0")) {
            testInput = number;
        } else if (!testInput.equals("0")) {
            testInput += number;
        }

        // Remove decimal point for digit counting
        String digitsOnly = testInput.replace(".", "").replace("-", "");

        if (digitsOnly.length() > MAX_DIGITS) {
            showError(getString(R.string.error_max_digits));
            return false;
        }

        return true;
    }

    private void addDecimal() {
        // Validation for decimal point
        if (!validateDecimalInput()) {
            return;
        }

        if (isNewCalculation) {
            currentInput = "0";
            isNewCalculation = false;
        }

        if (!hasDecimal && !currentInput.contains(".")) {
            if (currentInput.isEmpty()) {
                currentInput = "0";
            }
            currentInput += ".";
            hasDecimal = true;
            updateDisplay();
        }
    }

    private boolean validateDecimalInput() {
        // Check if decimal already exists
        if (hasDecimal || currentInput.contains(".")) {
            return false; // Silently ignore, don't show error
        }

        // Check if we're at max digits
        if (currentInput.length() >= MAX_DIGITS) {
            showError(getString(R.string.error_max_digits));
            return false;
        }

        return true;
    }

    private void setOperator(String op) {
        // Validate current input before setting operator
        if (!validateCurrentNumber()) {
            return;
        }

        if (!currentInput.isEmpty()) {
            if (!operator.isEmpty()) {
                // Chain calculations
                calculateResult();
                if (isError) return; // Don't continue if calculation resulted in error
            } else {
                try {
                    firstNumber = Double.parseDouble(currentInput);
                    if (!validateNumber(firstNumber)) {
                        return;
                    }
                } catch (NumberFormatException e) {
                    showError(getString(R.string.error_invalid_number));
                    return;
                }
            }
        }

        operator = op;
        isNewCalculation = true;
        hasDecimal = false;
        updateInputDisplay();
    }

    private boolean validateCurrentNumber() {
        if (currentInput.isEmpty()) {
            return false; // Silently ignore if no input
        }

        // Check for valid number format
        if (currentInput.equals(".") || currentInput.equals("-") || currentInput.equals("-.")) {
            showError(getString(R.string.error_incomplete_number));
            return false;
        }

        try {
            double value = Double.parseDouble(currentInput);
            return validateNumber(value);
        } catch (NumberFormatException e) {
            showError(getString(R.string.error_invalid_number));
            return false;
        }
    }

    private boolean validateNumber(double number) {
        if (Double.isNaN(number)) {
            showError(getString(R.string.error_invalid_number));
            return false;
        }

        if (Double.isInfinite(number)) {
            showError(getString(R.string.error_overflow));
            return false;
        }

        if (Math.abs(number) > MAX_VALUE) {
            showError(getString(R.string.error_number_too_large));
            return false;
        }

        return true;
    }

    private void calculateResult() {
        // Validate inputs before calculation
        if (currentInput.isEmpty() || operator.isEmpty()) {
            return; // Silently ignore incomplete operations
        }

        if (!validateCurrentNumber()) {
            return;
        }

        try {
            double secondNumber = Double.parseDouble(currentInput);

            // Additional validations for specific operations
            if (!validateOperation(firstNumber, secondNumber, operator)) {
                return;
            }

            double calcResult = performCalculation(firstNumber, secondNumber, operator);

            if (!validateNumber(calcResult)) {
                return;
            }

            // Format and display result
            String formattedResult = formatNumber(calcResult);

            // Check if formatted result is too long for display
            if (formattedResult.length() > MAX_DIGITS + 5) { // +5 for decimal and sign
                showError(getString(R.string.error_result_too_long));
                return;
            }

            result.setText(formattedResult);

            // Set up for next calculation
            currentInput = formattedResult;
            operator = "";
            firstNumber = calcResult;
            isNewCalculation = true;
            hasDecimal = formattedResult.contains(".");

        } catch (Exception e) {
            showError(getString(R.string.error_calculation));
        }
    }

    private boolean validateOperation(double first, double second, String op) {
        switch (op) {
            case "÷":
                if (Math.abs(second) < 1e-15) { // Very close to zero
                    showError(getString(R.string.error_div_zero));
                    return false;
                }
                // Check for potential overflow in division
                if (Math.abs(first) > MAX_VALUE * Math.abs(second)) {
                    showError(getString(R.string.error_overflow));
                    return false;
                }
                break;

            case "×":
                // Check for multiplication overflow
                if (Math.abs(first) > 0 && Math.abs(second) > MAX_VALUE / Math.abs(first)) {
                    showError(getString(R.string.error_overflow));
                    return false;
                }
                break;

            case "+":
            case "−":
                // Check for addition/subtraction overflow
                double result = (op.equals("+")) ? first + second : first - second;
                if (Math.abs(result) > MAX_VALUE) {
                    showError(getString(R.string.error_overflow));
                    return false;
                }
                break;
        }
        return true;
    }

    private double performCalculation(double first, double second, String op) {
        switch (op) {
            case "+":
                return first + second;
            case "−":
                return first - second;
            case "×":
                return first * second;
            case "÷":
                return first / second;
            default:
                throw new IllegalArgumentException("Invalid operator: " + op);
        }
    }

    private void backspace() {
        if (currentInput.isEmpty() || isNewCalculation || isError) {
            return; // Nothing to delete
        }

        if (currentInput.length() == 1) {
            currentInput = "0";
        } else {
            String lastChar = currentInput.substring(currentInput.length() - 1);
            if (lastChar.equals(".")) {
                hasDecimal = false;
            }
            currentInput = currentInput.substring(0, currentInput.length() - 1);
        }
        updateDisplay();
    }

    private void clearAll() {
        currentInput = "";
        operator = "";
        firstNumber = 0;
        isNewCalculation = true;
        hasDecimal = false;
        isError = false;
        result.setText(getString(R.string.display_zero));
        inputDisplay.setText("");
    }

    private void showError(String errorMessage) {
        isError = true;
        result.setText(errorMessage);
        inputDisplay.setText(getString(R.string.error_tap_clear));
    }

    private void updateDisplay() {
        if (currentInput.isEmpty()) {
            result.setText(getString(R.string.display_zero));
        } else {
            result.setText(currentInput);
        }
        // Update the input display to show complete calculation
        updateInputDisplay();
    }

    private void updateInputDisplay() {
        String display = "";

        if (firstNumber != 0 || !operator.isEmpty()) {
            display = formatNumber(firstNumber);

            if (!operator.isEmpty()) {
                display += " " + operator;

                // Show the second number if we're currently typing it
                if (!isNewCalculation && !currentInput.isEmpty()) {
                    display += " " + currentInput;
                }
            }
        }

        inputDisplay.setText(display);
    }

    private String formatNumber(double number) {
        // Handle special cases
        if (Double.isNaN(number)) {
            return getString(R.string.error_text);
        }

        if (Double.isInfinite(number)) {
            return number > 0 ? "∞" : "-∞";
        }

        // Format based on number size
        if (number == (long) number && Math.abs(number) < 1e10) {
            return String.valueOf((long) number);
        } else {
            String formatted = decimalFormat.format(number);

            // Handle very large/small numbers with scientific notation
            if (Math.abs(number) >= 1e10 || (Math.abs(number) < 1e-4 && number != 0)) {
                return String.format("%.4E", number);
            }

            return formatted;
        }
    }
}
