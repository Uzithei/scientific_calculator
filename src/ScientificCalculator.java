import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ScientificCalculator extends JFrame implements ActionListener {

    private JTextField display;
    private double currentValue = 0;
    private String pendingOperator = "";
    private boolean startNewInput = true;

    private static final String[] BUTTON_LABELS = {
        "sin", "cos", "tan", "log",
        "ln", "sqrt", "x^2", "x^y",
        "7", "8", "9", "/",
        "4", "5", "6", "*",
        "1", "2", "3", "-",
        "0", ".", "+/-", "+",
        "pi", "e", "C", "=",
    };

    public ScientificCalculator() {
        setTitle("Scientific Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        initUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(45, 45, 45));

        // Display
        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 28));
        display.setPreferredSize(new Dimension(380, 60));
        display.setBackground(new Color(30, 30, 30));
        display.setForeground(Color.WHITE);
        display.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        mainPanel.add(display, BorderLayout.NORTH);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(7, 4, 4, 4));
        buttonPanel.setBackground(new Color(45, 45, 45));

        for (String label : BUTTON_LABELS) {
            JButton button = new JButton(label);
            button.setFont(new Font("SansSerif", Font.PLAIN, 16));
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(90, 50));
            button.addActionListener(this);
            styleButton(button, label);
            buttonPanel.add(button);
        }

        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void styleButton(JButton button, String label) {
        button.setOpaque(true);
        button.setBorderPainted(false);
        if (label.matches("[0-9.]")) {
            button.setBackground(new Color(20, 20, 20));
            button.setForeground(Color.WHITE);
        } else if (label.equals("=")) {
            button.setBackground(new Color(0, 80, 200));
            button.setForeground(Color.WHITE);
        } else if (label.equals("C")) {
            button.setBackground(new Color(160, 30, 30));
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(new Color(30, 30, 30));
            button.setForeground(Color.WHITE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        switch (command) {
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
                handleDigit(command);
                break;
            case ".":
                handleDecimal();
                break;
            case "+": case "-": case "*": case "/": case "x^y":
                handleBinaryOperator(command);
                break;
            case "=":
                handleEquals();
                break;
            case "C":
                handleClear();
                break;
            case "+/-":
                handleNegate();
                break;
            case "sin":
                applyUnaryFunction(Math::sin, true);
                break;
            case "cos":
                applyUnaryFunction(Math::cos, true);
                break;
            case "tan":
                applyUnaryFunction(Math::tan, true);
                break;
            case "log":
                applyUnaryFunction(Math::log10, false);
                break;
            case "ln":
                applyUnaryFunction(Math::log, false);
                break;
            case "sqrt":
                applyUnaryFunction(Math::sqrt, false);
                break;
            case "x^2":
                applyUnaryFunction(v -> v * v, false);
                break;
            case "pi":
                display.setText(formatResult(Math.PI));
                startNewInput = true;
                break;
            case "e":
                display.setText(formatResult(Math.E));
                startNewInput = true;
                break;
        }
    }

    private void handleDigit(String digit) {
        if (startNewInput) {
            display.setText(digit);
            startNewInput = false;
        } else {
            display.setText(display.getText() + digit);
        }
    }

    private void handleDecimal() {
        if (startNewInput) {
            display.setText("0.");
            startNewInput = false;
        } else if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void handleBinaryOperator(String op) {
        if (!pendingOperator.isEmpty() && !startNewInput) {
            handleEquals();
        }
        currentValue = getDisplayValue();
        pendingOperator = op;
        startNewInput = true;
    }

    private void handleEquals() {
        if (pendingOperator.isEmpty()) return;

        double input = getDisplayValue();
        double result;

        switch (pendingOperator) {
            case "+":   result = currentValue + input; break;
            case "-":   result = currentValue - input; break;
            case "*":   result = currentValue * input; break;
            case "/":
                if (input == 0) {
                    display.setText("Error");
                    pendingOperator = "";
                    startNewInput = true;
                    return;
                }
                result = currentValue / input;
                break;
            case "x^y": result = Math.pow(currentValue, input); break;
            default:    result = input;
        }

        display.setText(formatResult(result));
        pendingOperator = "";
        startNewInput = true;
    }

    private void handleClear() {
        display.setText("0");
        currentValue = 0;
        pendingOperator = "";
        startNewInput = true;
    }

    private void handleNegate() {
        double value = getDisplayValue();
        display.setText(formatResult(-value));
    }

    @FunctionalInterface
    interface MathFunction {
        double apply(double value);
    }

    private void applyUnaryFunction(MathFunction func, boolean usesRadians) {
        double value = getDisplayValue();
        if (usesRadians) {
            value = Math.toRadians(value);
        }
        double result = func.apply(value);
        display.setText(formatResult(result));
        startNewInput = true;
    }

    private double getDisplayValue() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatResult(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "Error";
        }
        if (value == (long) value && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new ScientificCalculator().setVisible(true);
        });
    }
}
