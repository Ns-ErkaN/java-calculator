import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class Calculator extends JFrame implements ActionListener {

    // Dark theme color palette (Windows 11-inspired)
    private static final Color BG_WINDOW = new Color(32, 32, 32);
    private static final Color BG_PANEL = new Color(40, 40, 40);
    private static final Color BORDER_SUBTLE = new Color(58, 58, 58);

    private static final Color BTN_NUMBER = new Color(59, 59, 59);
    private static final Color BTN_NUMBER_HOVER = new Color(74, 74, 74);
    private static final Color BTN_NUMBER_PRESSED = new Color(46, 46, 46);

    private static final Color BTN_OPERATOR = new Color(48, 48, 48);
    private static final Color BTN_OPERATOR_HOVER = new Color(64, 64, 64);
    private static final Color BTN_OPERATOR_PRESSED = new Color(38, 38, 38);

    private static final Color BTN_EQUALS = new Color(118, 185, 237);
    private static final Color BTN_EQUALS_HOVER = new Color(104, 170, 222);
    private static final Color BTN_EQUALS_PRESSED = new Color(88, 150, 200);

    private static final Color TEXT_PRIMARY = new Color(245, 245, 245);
    private static final Color TEXT_MUTED = new Color(170, 170, 170);
    private static final Color TEXT_EQUALS = new Color(18, 18, 18);

    private static final Color SCROLL_THUMB = new Color(88, 88, 88);
    private static final Color SCROLL_THUMB_HOVER = new Color(122, 122, 122);
    private static final Color HISTORY_SELECTION = new Color(60, 88, 114);

    private final JLabel expressionLabel;
    private final JTextField display;
    private final DefaultListModel<String> historyModel;
    private BigDecimal firstNumber = BigDecimal.ZERO;
    private String operator = "";
    private boolean isNewInput = true;

    public Calculator() {
        setTitle("Java Calculator - Standard v1.1");
        setSize(580, 470);
        setMinimumSize(new Dimension(520, 420));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 0));
        getContentPane().setBackground(BG_WINDOW);

        // Main calculator panel (display + keypad)
        JPanel calculatorPanel = new JPanel(new BorderLayout(0, 10));
        calculatorPanel.setBackground(BG_WINDOW);
        calculatorPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 0));

        // Display card (pending expression + active value)
        JPanel displayPanel = new JPanel(new BorderLayout(0, 2));
        displayPanel.setBackground(BG_PANEL);
        displayPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(10, 14, 12, 14)));

        expressionLabel = new JLabel(" ");
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        expressionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        expressionLabel.setForeground(TEXT_MUTED);
        displayPanel.add(expressionLabel, BorderLayout.NORTH);

        display = new JTextField("0");
        display.setEditable(false);
        display.setOpaque(true);
        display.setBackground(BG_PANEL);
        display.setForeground(TEXT_PRIMARY);
        display.setCaretColor(TEXT_PRIMARY);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Segoe UI", Font.BOLD, 34));
        display.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        displayPanel.add(display, BorderLayout.CENTER);

        calculatorPanel.add(displayPanel, BorderLayout.NORTH);

        // Windows Standard keypad (5 rows x 4 cols)
        JPanel keypadPanel = new JPanel(new GridLayout(5, 4, 8, 8));
        keypadPanel.setBackground(BG_WINDOW);

        String[] buttons = {
            "CE",  "C", "<-", "/",
            "7",   "8", "9",  "*",
            "4",   "5", "6",  "-",
            "1",   "2", "3",  "+",
            "+/-", "0", ".",  "="
        };

        Font numberFont = new Font("Segoe UI", Font.BOLD, 18);
        Font operatorFont = new Font("Segoe UI", Font.PLAIN, 17);
        Font equalsFont = new Font("Segoe UI", Font.BOLD, 22);

        for (String label : buttons) {
            JButton button;
            if (label.equals("=")) {
                button = createStyledButton(
                        label, BTN_EQUALS, BTN_EQUALS_HOVER, BTN_EQUALS_PRESSED,
                        TEXT_EQUALS, equalsFont, 10, BTN_EQUALS_HOVER);
            } else if (label.matches("[0-9]") || label.equals(".") || label.equals("+/-")) {
                button = createStyledButton(
                        label, BTN_NUMBER, BTN_NUMBER_HOVER, BTN_NUMBER_PRESSED,
                        TEXT_PRIMARY, numberFont, 10, BORDER_SUBTLE);
            } else {
                button = createStyledButton(
                        label, BTN_OPERATOR, BTN_OPERATOR_HOVER, BTN_OPERATOR_PRESSED,
                        TEXT_PRIMARY, operatorFont, 10, BORDER_SUBTLE);
            }
            button.addActionListener(this);
            keypadPanel.add(button);
        }

        calculatorPanel.add(keypadPanel, BorderLayout.CENTER);
        add(calculatorPanel, BorderLayout.CENTER);

        // Right-side calculation history panel
        historyModel = new DefaultListModel<>();

        JPanel historyPanel = new JPanel(new BorderLayout(0, 8));
        historyPanel.setBackground(BG_WINDOW);
        historyPanel.setPreferredSize(new Dimension(210, 0));
        historyPanel.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 14));

        JPanel historyHeader = new JPanel(new BorderLayout());
        historyHeader.setBackground(BG_WINDOW);

        JLabel historyTitle = new JLabel("History");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        historyTitle.setForeground(TEXT_PRIMARY);

        JButton clearHistoryButton = createStyledButton(
                "Clear", BTN_OPERATOR, BTN_OPERATOR_HOVER, BTN_OPERATOR_PRESSED,
                TEXT_PRIMARY, new Font("Segoe UI", Font.PLAIN, 12), 8, BORDER_SUBTLE);
        clearHistoryButton.setPreferredSize(new Dimension(60, 26));
        clearHistoryButton.setMargin(new Insets(0, 0, 0, 0));
        clearHistoryButton.addActionListener(e -> historyModel.clear());

        historyHeader.add(historyTitle, BorderLayout.WEST);
        historyHeader.add(clearHistoryButton, BorderLayout.EAST);

        JList<String> historyList = new JList<>(historyModel);
        historyList.setBackground(BG_PANEL);
        historyList.setForeground(TEXT_PRIMARY);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                label.setBackground(isSelected ? HISTORY_SELECTION : BG_PANEL);
                label.setForeground(TEXT_PRIMARY);
                label.setOpaque(true);
                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(BG_PANEL);
        scrollPane.setBackground(BG_PANEL);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        historyPanel.add(historyHeader, BorderLayout.NORTH);
        historyPanel.add(scrollPane, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);

        setVisible(true);
    }

    private JButton createStyledButton(
            String text,
            Color baseColor,
            Color hoverColor,
            Color pressedColor,
            Color textColor,
            Font font,
            int arc,
            Color borderColor) {

        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                ButtonModel model = getModel();
                if (model.isPressed()) {
                    g2.setColor(pressedColor);
                } else if (model.isRollover()) {
                    g2.setColor(hoverColor);
                } else {
                    g2.setColor(baseColor);
                }

                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(font);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.trackColor = BG_PANEL;
            this.thumbColor = SCROLL_THUMB;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(BG_PANEL);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging || isThumbRollover() ? SCROLL_THUMB_HOVER : SCROLL_THUMB);
            g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 2,
                    thumbBounds.width - 2, thumbBounds.height - 4, 6, 6);
            g2.dispose();
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.matches("[0-9]")) {
            if (operator.isEmpty() && isNewInput) {
                expressionLabel.setText(" ");
            }
            if (isNewInput || display.getText().equals("0")) {
                display.setText(command);
                isNewInput = false;
            } else {
                display.setText(display.getText() + command);
            }
        } else if (command.equals(".")) {
            if (operator.isEmpty() && isNewInput) {
                expressionLabel.setText(" ");
            }
            if (isNewInput || display.getText().equals("Error")) {
                display.setText("0.");
                isNewInput = false;
            } else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
        } else if (command.equals("CE")) {
            display.setText("0");
            if (operator.isEmpty()) {
                expressionLabel.setText(" ");
            }
            isNewInput = true;
        } else if (command.equals("C")) {
            display.setText("0");
            expressionLabel.setText(" ");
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
            expressionLabel.setText(formatNumber(firstNumber) + " " + operator);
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
                    expressionLabel.setText(" ");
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
        String expr = formatNumber(firstNumber) + " " + operator + " "
                + formatNumber(secondNumber) + " =";
        expressionLabel.setText(expr);
        historyModel.add(0, expr + " " + formattedResult);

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
