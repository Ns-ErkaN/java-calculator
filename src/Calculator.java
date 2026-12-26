import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.swing.*;

public class Calculator extends JFrame implements ActionListener {

    private final JTextField display;
    private final DefaultListModel<String> historyModel;
    private BigDecimal firstNumber = BigDecimal.ZERO;
    private String operator = "";
    private boolean isNewInput = true;

    public Calculator() {
        setTitle("Java Calculator - Standard v1.1");
        setSize(540, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Main calculator panel (display + buttons)
        JPanel calculatorPanel = new JPanel(new BorderLayout(8, 8));

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Segoe UI", Font.BOLD, 34));
        display.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        calculatorPanel.add(display, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(5, 4, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 0));

        String[] buttons = {
            "CE",  "C", "<-", "/",
            "7",   "8", "9",  "*",
            "4",   "5", "6",  "-",
            "1",   "2", "3",  "+",
            "+/-", "0", ".",  "="
        };

        for (String label : buttons) {
            JButton button = new JButton(label);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            button.setFocusPainted(false);
            button.addActionListener(this);
            panel.add(button);
        }

        calculatorPanel.add(panel, BorderLayout.CENTER);
        add(calculatorPanel, BorderLayout.CENTER);

        // Right-side calculation history panel
        historyModel = new DefaultListModel<>();

        JPanel historyPanel = new JPanel(new BorderLayout(6, 6));
        historyPanel.setPreferredSize(new Dimension(200, 0));
        historyPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 10, 10));

        JPanel historyHeader = new JPanel(new BorderLayout());
        JLabel historyTitle = new JLabel("History");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton clearHistoryButton = new JButton("Clear");
        clearHistoryButton.setFocusPainted(false);
        clearHistoryButton.setMargin(new Insets(2, 8, 2, 8));
        clearHistoryButton.addActionListener(e -> historyModel.clear());

        historyHeader.add(historyTitle, BorderLayout.WEST);
        historyHeader.add(clearHistoryButton, BorderLayout.EAST);

        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        historyPanel.add(historyHeader, BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(historyList), BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.matches("[0-9]")) {
            if (isNewInput || display.getText().equals("0")) {
                display.setText(command);
                isNewInput = false;
            } else {
                display.setText(display.getText() + command);
            }
        } else if (command.equals(".")) {
            if (isNewInput || display.getText().equals("Error")) {
                display.setText("0.");
                isNewInput = false;
            } else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
        } else if (command.equals("CE")) {
            display.setText("0");
            isNewInput = true;
        } else if (command.equals("C")) {
            display.setText("0");
            firstNumber = BigDecimal.ZERO;
            operator = "";
            isNewInput = true;
        } else if (command.equals("<-")) {
            if (isNewInput || display.getText().equals("Error")) {
                return;
            }
            String text = display.getText();
            if (text.length() <= 1 || (text.length() == 2 && text.startsWith("-"))) {
                display.setText("0");
                isNewInput = true;
            } else {
                display.setText(text.substring(0, text.length() - 1));
            }
        } else if (command.equals("+/-")) {
            String text = display.getText();
            if (text.equals("Error") || text.equals("0") || text.equals("0.")) {
                return;
            }
            if (text.startsWith("-")) {
                display.setText(text.substring(1));
            } else {
                display.setText("-" + text);
            }
        } else if (command.equals("=")) {
            if (!operator.isEmpty()) {
                calculate();
            }
        } else {
            // Basic arithmetic operators (+, -, *, /)
            if (display.getText().equals("Error")) {
                return;
            }
            if (!operator.isEmpty() && !isNewInput) {
                if (!calculate()) {
                    return;
                }
            }
            firstNumber = new BigDecimal(display.getText());
            operator = command;
            isNewInput = true;
        }
    }

    private boolean calculate() {
        BigDecimal secondNumber;
        try {
            secondNumber = new BigDecimal(display.getText());
        } catch (NumberFormatException ex) {
            return false;
        }

        BigDecimal result;
        switch (operator) {
            case "+":
                result = firstNumber.add(secondNumber);
                break;
            case "-":
                result = firstNumber.subtract(secondNumber);
                break;
            case "*":
                result = firstNumber.multiply(secondNumber);
                break;
            case "/":
                if (secondNumber.compareTo(BigDecimal.ZERO) == 0) {
                    display.setText("Error");
                    firstNumber = BigDecimal.ZERO;
                    operator = "";
                    isNewInput = true;
                    return false;
                }
                result = firstNumber.divide(secondNumber, 15, RoundingMode.HALF_UP);
                break;
            default:
                return true;
        }

        String formattedResult = formatNumber(result);
        String entry = formatNumber(firstNumber) + " " + operator + " "
                + formatNumber(secondNumber) + " = " + formattedResult;
        historyModel.add(0, entry);

        display.setText(formattedResult);
        firstNumber = new BigDecimal(formattedResult);
        operator = "";
        isNewInput = true;
        return true;
    }

    private String formatNumber(BigDecimal number) {
        if (number.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return number.stripTrailingZeros().toPlainString();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(Calculator::new);
    }
}
