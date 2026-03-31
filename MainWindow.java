import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MainWindow {

    // ── Declare components at class level so all methods can access them ──
    static JTextField relationField;
    static JTextField attributesField;
    static JTextField fdField;
    static JTextField pkField;
    static JTable resultTable;
    static DefaultTableModel tableModel;

    public static void main(String[] args) {

        // ── Frame Setup ──
        JFrame frame = new JFrame("Automated Normalisation System");
        frame.setSize(950, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        // ── Title Label ──
        JLabel titleLabel = new JLabel("Automated Database Normalisation System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
        frame.add(titleLabel, BorderLayout.NORTH);

        // ── Input Panel ──
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input"));

        // Row 1 — Relation Name
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Relation Name:                      "));
        relationField = new JTextField(28);
        row1.add(relationField);
        inputPanel.add(row1);

        // Row 2 — Attributes
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Attributes (comma separated):       "));
        attributesField = new JTextField(28);
        row2.add(attributesField);
        inputPanel.add(row2);

        // Row 3 — Primary Key
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.add(new JLabel("Primary Key (comma separated):      "));
        pkField = new JTextField(28);
        row3.add(pkField);
        inputPanel.add(row3);

        // Row 4 — FDs
        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row4.add(new JLabel("Functional Dependencies             "));
        fdField = new JTextField(28);
        row4.add(fdField);

        // Small hint label so user knows the format
        JLabel hintLabel = new JLabel("  format: A->B; A,B->C");
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        hintLabel.setForeground(Color.GRAY);
        row4.add(hintLabel);
        inputPanel.add(row4);

        // Row 5 — Buttons
        JPanel row5 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton analyzeBtn = new JButton("Analyze & Normalize");
        JButton clearBtn   = new JButton("Clear");
        row5.add(analyzeBtn);
        row5.add(clearBtn);
        inputPanel.add(row5);

        // ── Result Table ──
        String[] columns = {"Relation", "Attributes", "Primary Key", "Normal Form"};
        tableModel  = new DefaultTableModel(columns, 0); // 0 = start with 0 rows
        resultTable = new JTable(tableModel);
        // Make columns wider so text doesn't get cut off
        resultTable.getColumnModel().getColumn(0).setPreferredWidth(160);  // Relation
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(320);  // Attributes
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(200);  // Primary Key
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(180);  // Normal Form

// Auto resize off so our widths are respected
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        resultTable.setRowHeight(28);
        resultTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Normalisation Results"));

        // ── Status Bar at bottom ──
        JLabel statusLabel = new JLabel("  Ready. Enter relation details and click Analyze.");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // ── Button Actions ──
        analyzeBtn.addActionListener(e -> {
            // 1. Read input
            String relName    = relationField.getText().trim();
            String attrsInput = attributesField.getText().trim();
            String pkInput    = pkField.getText().trim();
            String fdInput    = fdField.getText().trim();

            // 2. Validate — don't run on empty input
            if (relName.isEmpty() || attrsInput.isEmpty() || pkInput.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                    "Please fill in Relation Name, Attributes, and Primary Key.",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 3. Parse input into objects
            InputParser parser = new InputParser();
            ArrayList<String> attributes = parser.parseAttributes(attrsInput);
            ArrayList<String> primaryKey = parser.parseAttributes(pkInput);
            ArrayList<Functionaldep> fds = parser.parseFDs(fdInput);

            // 4. Build the Relation object
            Relation relation = new Relation(relName, attributes, primaryKey, fds);

            // 5. Run the engine
            NormalizationEngine engine = new NormalizationEngine();
            String normalForm = engine.detectNormalForm(relation);

            // 6. Add original relation to the result table
            tableModel.setRowCount(0); // clear previous results
            tableModel.addRow(new Object[]{
                relation.relationName,
                relation.getAttributesAsString(),
                relation.getPrimaryKeyAsString(),
                normalForm
            });

            // 7. If not in BCNF, decompose and show the resulting relations
            if (!normalForm.equals("BCNF")) {
                ArrayList<Relation> decomposed = engine.decomposeTo3NF(relation);
                if (!decomposed.isEmpty()) {
                    // Add a separator row
                    tableModel.addRow(new Object[]{"── Decomposed into ──", "", "", ""});

                    for (Relation r : decomposed) {
                        String subForm = engine.detectNormalForm(r);
                        tableModel.addRow(new Object[]{
                            r.relationName,
                            r.getAttributesAsString(),
                            r.getPrimaryKeyAsString(),
                            subForm
                        });
                    }
                }
            }

            // 8. Update status bar
            statusLabel.setText("  Done! Detected: " + normalForm
                + " for relation '" + relName + "'");
        });

        // Clear button — resets everything
        clearBtn.addActionListener(e -> {
            relationField.setText("");
            attributesField.setText("");
            pkField.setText("");
            fdField.setText("");
            tableModel.setRowCount(0);
            statusLabel.setText("  Cleared. Enter new relation details.");
        });

        // ── Assemble the frame ──
        frame.add(inputPanel,  BorderLayout.NORTH);
        frame.add(scrollPane,  BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null); // center on screen
        frame.setVisible(true);
    }
}
