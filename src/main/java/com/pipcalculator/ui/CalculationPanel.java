package com.pipcalculator.ui;

import com.pipcalculator.model.AccountCurrency;
import com.pipcalculator.model.CalculationResult;
import com.pipcalculator.model.ForexPair;
import com.pipcalculator.service.PipCalculationService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;

public class CalculationPanel extends JPanel {

    private final PipCalculationService service = new PipCalculationService();

    private final JComboBox<ForexPair> pairCombo = new JComboBox<>(ForexPair.values());
    private final JComboBox<AccountCurrency> currencyCombo = new JComboBox<>(AccountCurrency.values());

    private final JFormattedTextField entryField = createNumberField("#0.00000");
    private final JFormattedTextField stopLossField = createNumberField("#0.00000");
    private final JFormattedTextField balanceField = createNumberField("#,##0.00");
    private final JFormattedTextField riskField = createNumberField("#0.0#");
    private final JFormattedTextField conversionField = createNumberField("#0.00000");

    private final JLabel conversionLabel = new JLabel("Tasa conversión:");
    private final JPanel conversionPanel = new JPanel(new BorderLayout(5, 0));

    private final JLabel resultLabel = new JLabel("—", SwingConstants.CENTER);
    private final JLabel subtitleLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel detailLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);

    public CalculationPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        setupListeners();
        pairCombo.addActionListener(e -> updateConversionVisibility());
        riskField.setValue(2.0);
    }

    private void buildUI() {
        JPanel inputs = new JPanel(new GridBagLayout());
        inputs.setBorder(BorderFactory.createTitledBorder("Datos de entrada"));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 5, 3, 5);
        c.weightx = 1;

        int row = 0;
        addRow(inputs, c, row++, "Par Forex:", pairCombo);
        addRow(inputs, c, row++, "Moneda cuenta:", currencyCombo);
        addRow(inputs, c, row++, "Balance:", balanceField);
        addRow(inputs, c, row++, "Riesgo (%):", riskField);
        addRow(inputs, c, row++, "Entrada:", entryField);
        addRow(inputs, c, row++, "Stop Loss:", stopLossField);

        conversionPanel.add(conversionLabel, BorderLayout.WEST);
        conversionPanel.add(conversionField, BorderLayout.CENTER);
        addRow(inputs, c, row++, "", conversionPanel);
        updateConversionVisibility();

        JPanel outputs = new JPanel(new GridBagLayout());
        outputs.setBorder(BorderFactory.createTitledBorder("Resultado"));
        GridBagConstraints oc = new GridBagConstraints();
        oc.insets = new Insets(5, 5, 5, 5);
        oc.gridx = 0;
        oc.gridy = 0;
        oc.weightx = 1;

        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        resultLabel.setForeground(new Color(0, 100, 0));
        outputs.add(resultLabel, oc);

        oc.gridy = 1;
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        outputs.add(subtitleLabel, oc);

        oc.gridy = 2;
        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        outputs.add(detailLabel, oc);

        oc.gridy = 3;
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        outputs.add(errorLabel, oc);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, inputs, outputs);
        split.setResizeWeight(0.45);
        split.setDividerLocation(320);
        add(split, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, Component comp) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(comp, c);
    }

    private void setupListeners() {
        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { recalculate(); }
            @Override public void removeUpdate(DocumentEvent e) { recalculate(); }
            @Override public void changedUpdate(DocumentEvent e) { recalculate(); }
        };
        for (JFormattedTextField f : new JFormattedTextField[]{
                entryField, stopLossField, balanceField, riskField, conversionField
        }) {
            f.getDocument().addDocumentListener(dl);
        }
        pairCombo.addActionListener(e -> recalculate());
        currencyCombo.addActionListener(e -> {
            updateConversionVisibility();
            recalculate();
        });
    }

    private void updateConversionVisibility() {
        ForexPair pair = (ForexPair) pairCombo.getSelectedItem();
        AccountCurrency ccy = (AccountCurrency) currencyCombo.getSelectedItem();
        boolean visible = pair != null && ccy != null
            && !pair.getQuoteCurrency().equals(ccy.getCode());
        conversionLabel.setVisible(visible);
        conversionField.setVisible(visible);
        conversionPanel.setVisible(visible);
        if (!visible) {
            conversionField.setText("");
        }
    }

    void recalculate() {
        try {
            ForexPair pair = (ForexPair) pairCombo.getSelectedItem();
            AccountCurrency ccy = (AccountCurrency) currencyCombo.getSelectedItem();
            if (pair == null || ccy == null) return;

            double entry = parseField(entryField);
            double sl = parseField(stopLossField);
            double balance = parseField(balanceField);
            double risk = parseField(riskField);
            Double conv = parseFieldOptional(conversionField);

            if (entry <= 0 || sl <= 0 || balance <= 0 || risk <= 0) {
                clearResults();
                return;
            }

            CalculationResult result = service.calculate(pair, ccy, entry, sl, balance, risk, conv);

            if (result.isError()) {
                clearResults();
                errorLabel.setText(result.errorMessage());
                return;
            }
            errorLabel.setText(" ");

            DecimalFormat df4 = new DecimalFormat("#,##0.0000");
            DecimalFormat df2 = new DecimalFormat("#,##0.00");
            DecimalFormat dfPip = new DecimalFormat("#,##0.0");

            resultLabel.setText(df4.format(result.positionSizeLots()) + " lotes");

            double miniLots = result.positionSizeLots() * 10;
            double microLots = result.positionSizeLots() * 100;
            subtitleLabel.setText(
                df4.format(miniLots) + " mini lotes  •  "
                + df4.format(microLots) + " micro lotes"
            );

            detailLabel.setText(
                "Riesgo: " + ccy.getSymbol() + df2.format(result.riskAmount())
                + "  •  Distancia: " + dfPip.format(result.slDistancePips()) + " pips"
                + "  •  Valor pip: " + ccy.getSymbol() + df2.format(result.pipValueInAccountCurrency())
            );

        } catch (Exception e) {
            clearResults();
            errorLabel.setText("Error en los datos ingresados.");
        }
    }

    private void clearResults() {
        resultLabel.setText("—");
        subtitleLabel.setText(" ");
        detailLabel.setText(" ");
    }

    private double parseField(JFormattedTextField field) {
        Object v = field.getValue();
        if (v instanceof Number n) return n.doubleValue();
        String t = field.getText().trim().replace(",", "");
        if (t.isEmpty()) return 0;
        return Double.parseDouble(t);
    }

    private Double parseFieldOptional(JFormattedTextField field) {
        Object v = field.getValue();
        if (v instanceof Number n && n.doubleValue() > 0) return n.doubleValue();
        String t = field.getText().trim().replace(",", "");
        if (t.isEmpty()) return null;
        double d = Double.parseDouble(t);
        return d > 0 ? d : null;
    }

    private static JFormattedTextField createNumberField(String pattern) {
        NumberFormat format = new DecimalFormat(pattern);
        format.setMinimumFractionDigits(0);
        NumberFormatter formatter = new NumberFormatter(format);
        formatter.setAllowsInvalid(true);
        formatter.setOverwriteMode(false);
        JFormattedTextField field = new JFormattedTextField(formatter);
        field.setColumns(12);
        field.setHorizontalAlignment(SwingConstants.RIGHT);
        return field;
    }
}
