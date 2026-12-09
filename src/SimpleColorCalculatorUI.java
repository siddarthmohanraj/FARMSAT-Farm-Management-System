import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SimpleColorCalculatorUI extends JFrame implements ActionListener {

    private JTextField num1Field, num2Field, num3Field;
    private JLabel resultLabel;

    // Button color definitions (matched to screenshot)
    private static final Color GREEN        = new Color(72,  169,  83);
    private static final Color INDIGO       = new Color(63,   81, 181);
    private static final Color RED          = new Color(196,  36,  36);
    private static final Color ORANGE_RED   = new Color(210,  69,  22);
    private static final Color OLIVE        = new Color(163, 163,  36);
    private static final Color PURPLE       = new Color(148,  33, 147);
    private static final Color HOT_PINK     = new Color(214,  36, 159);
    private static final Color PINK         = new Color(228, 100, 175);
    private static final Color LIME         = new Color(180, 195,  38);
    private static final Color DARK_NAVY    = new Color( 22,  33, 100);
    private static final Color CYAN         = new Color( 20, 183, 210);
    private static final Color DARK_OLIVE   = new Color( 55, 100,  33);
    private static final Color LAVENDER     = new Color(173, 120, 210);
    private static final Color SALMON_PINK  = new Color(228, 100, 148);
    private static final Color DARK_RED     = new Color(138,  19,  40);
    private static final Color DARK_TEAL    = new Color( 21, 133, 130);
    private static final Color ORANGE       = new Color(210, 100,  27);
    private static final Color STEEL_BLUE   = new Color( 42, 100, 185);
    private static final Color VIOLET       = new Color(110,  47, 175);
    private static final Color MED_PURPLE   = new Color(128,  80, 185);

    public SimpleColorCalculatorUI() {
        setTitle("Simple Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        setResizable(false);

        // ── Top panel: input fields ──────────────────────────────────────────
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 6));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        inputPanel.setBackground(Color.WHITE);

        Font labelFont = new Font("SansSerif", Font.PLAIN, 13);

        JLabel lbl1 = new JLabel("Number 1:");
        JLabel lbl2 = new JLabel("Number 2:");
        JLabel lbl3 = new JLabel("Number 3:");
        lbl1.setFont(labelFont);
        lbl2.setFont(labelFont);
        lbl3.setFont(labelFont);

        num1Field = new JTextField();
        num2Field = new JTextField();
        num3Field = new JTextField();

        inputPanel.add(lbl1);   inputPanel.add(num1Field);
        inputPanel.add(lbl2);   inputPanel.add(num2Field);
        inputPanel.add(lbl3);   inputPanel.add(num3Field);

        add(inputPanel, BorderLayout.NORTH);

        // ── Center panel: buttons ────────────────────────────────────────────
        JPanel buttonPanel = new JPanel(new GridLayout(10, 2, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        buttonPanel.setBackground(Color.WHITE);

        String[][] btnData = {
                {"Add +",              "Subtract -"},
                {"Multiply *",         "Divide /"},
                {"Exponent ^",         "Remainder %"},
                {"(a+b)^2",            "(a-b)^2"},
                {"(a^2)+(b^2)",        "(a^2)-(b^2)"},
                {"(a+b)^3",            "(a-b)^3"},
                {"(a^3)+(b^3)",        "(a^3)-(b^3)"},
                {"e^(a+b)",            "Average (a+b)/2"},
                {"Maximum of a and b", "Minimum of a and b"},
                {"(a+b)^n",            "(a*b)^n"}
        };

        Color[][] btnColors = {
                {GREEN,      INDIGO},
                {RED,        ORANGE_RED},
                {OLIVE,      PURPLE},
                {HOT_PINK,   PINK},
                {LIME,       DARK_NAVY},
                {CYAN,       DARK_OLIVE},
                {LAVENDER,   SALMON_PINK},
                {DARK_RED,   DARK_TEAL},
                {ORANGE,     STEEL_BLUE},
                {VIOLET,     MED_PURPLE}
        };

        Font btnFont = new Font("SansSerif", Font.BOLD, 12);

        for (int row = 0; row < btnData.length; row++) {
            for (int col = 0; col < 2; col++) {
                JButton btn = new JButton(btnData[row][col]);
                btn.setBackground(btnColors[row][col]);
                btn.setForeground(Color.WHITE);
                btn.setFont(btnFont);
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                btn.addActionListener(this);
                buttonPanel.add(btn);
            }
        }

        add(buttonPanel, BorderLayout.CENTER);

        // ── Bottom panel: result label ───────────────────────────────────────
        JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 6));
        resultPanel.setBackground(Color.WHITE);

        resultLabel = new JLabel("Result:");
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        resultPanel.add(resultLabel);

        add(resultPanel, BorderLayout.SOUTH);

        // ── Final frame sizing ───────────────────────────────────────────────
        pack();
        setSize(390, 620);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Helper: parse field safely ───────────────────────────────────────────
    private double getNum(JTextField field, String name) throws NumberFormatException {
        String text = field.getText().trim();
        if (text.isEmpty()) throw new NumberFormatException(name + " is empty.");
        return Double.parseDouble(text);
    }

    // ── Action handler ───────────────────────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        double a = 0, b = 0, n = 0;
        double result = 0;

        try {
            switch (cmd) {
                // Operations needing only a and b
                case "Add +":
                case "Subtract -":
                case "Multiply *":
                case "Divide /":
                case "Exponent ^":
                case "Remainder %":
                case "(a+b)^2":
                case "(a-b)^2":
                case "(a^2)+(b^2)":
                case "(a^2)-(b^2)":
                case "(a+b)^3":
                case "(a-b)^3":
                case "(a^3)+(b^3)":
                case "(a^3)-(b^3)":
                case "e^(a+b)":
                case "Average (a+b)/2":
                case "Maximum of a and b":
                case "Minimum of a and b":
                    a = getNum(num1Field, "Number 1");
                    b = getNum(num2Field, "Number 2");
                    break;

                // Operations needing a, b, and n
                case "(a+b)^n":
                case "(a*b)^n":
                    a = getNum(num1Field, "Number 1");
                    b = getNum(num2Field, "Number 2");
                    n = getNum(num3Field, "Number 3 (n)");
                    break;
            }

            switch (cmd) {
                case "Add +":              result = a + b;                            break;
                case "Subtract -":         result = a - b;                            break;
                case "Multiply *":         result = a * b;                            break;
                case "Divide /":
                    if (b == 0) { resultLabel.setText("Result: Error – Division by zero"); return; }
                    result = a / b;
                    break;
                case "Exponent ^":         result = Math.pow(a, b);                   break;
                case "Remainder %":        result = a % b;                            break;
                case "(a+b)^2":            result = Math.pow(a + b, 2);               break;
                case "(a-b)^2":            result = Math.pow(a - b, 2);               break;
                case "(a^2)+(b^2)":        result = Math.pow(a, 2) + Math.pow(b, 2); break;
                case "(a^2)-(b^2)":        result = Math.pow(a, 2) - Math.pow(b, 2); break;
                case "(a+b)^3":            result = Math.pow(a + b, 3);               break;
                case "(a-b)^3":            result = Math.pow(a - b, 3);               break;
                case "(a^3)+(b^3)":        result = Math.pow(a, 3) + Math.pow(b, 3); break;
                case "(a^3)-(b^3)":        result = Math.pow(a, 3) - Math.pow(b, 3); break;
                case "e^(a+b)":            result = Math.exp(a + b);                  break;
                case "Average (a+b)/2":    result = (a + b) / 2.0;                   break;
                case "Maximum of a and b": result = Math.max(a, b);                   break;
                case "Minimum of a and b": result = Math.min(a, b);                   break;
                case "(a+b)^n":            result = Math.pow(a + b, n);               break;
                case "(a*b)^n":            result = Math.pow(a * b, n);               break;
            }

            // Format: show as integer if result is a whole number
            if (result == Math.floor(result) && !Double.isInfinite(result)) {
                resultLabel.setText("Result: " + (long) result);
            } else {
                resultLabel.setText("Result: " + result);
            }

        } catch (NumberFormatException ex) {
            resultLabel.setText("Result: Invalid input – " + ex.getMessage());
        }
    }

    // ── Entry point ──────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimpleColorCalculatorUI());
    }
}